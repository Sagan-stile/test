package com.taxi.notification.worker;

import com.taxi.notification.model.NotificationTask;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationWorkerService {

    private final TaskProcessor taskProcessor;

    @Value("${worker.pool-size:4}")
    private int poolSize;

    @Value("${worker.poll-interval-ms:2000}")
    private long pollIntervalMs;

    private ExecutorService executorService;
    private final AtomicBoolean running = new AtomicBoolean(false);

    @PostConstruct
    public void start() {
        running.set(true);
        executorService = Executors.newFixedThreadPool(poolSize);

        for (int i = 0; i < poolSize; i++) {
            final int workerId = i + 1;
            executorService.submit(() -> workerLoop(workerId));
        }

        log.info("Пул воркеров запущен: {} потоков", poolSize);
    }

    @PreDestroy
    public void stop() {
        log.info("Останавливаем воркеры (graceful shutdown)...");
        running.set(false);
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(30, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
                log.warn("Принудительная остановка воркеров");
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
        log.info("Воркеры остановлены");
    }

    private void workerLoop(int workerId) {
        log.info("[Worker-{}] Запущен", workerId);

        while (running.get()) {
            try {
                boolean processed = processNextTask(workerId);
                if (!processed) {
                    Thread.sleep(pollIntervalMs);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.error("[Worker-{}] Ошибка: {}", workerId, e.getMessage());
                try {
                    Thread.sleep(pollIntervalMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        log.info("[Worker-{}] Остановлен", workerId);
    }

    private boolean processNextTask(int workerId) {
        Optional<NotificationTask> optTask = taskProcessor.claimNextTask();

        if (optTask.isEmpty()) {
            return false;
        }

        NotificationTask task = optTask.get();
        log.info("[Worker-{}] Обработка задачи id={}, попытка {}", workerId, task.getId(), task.getAttempts());

        try {
            Thread.sleep(500 + (long) (Math.random() * 1000));

            log.info("[Worker-{}] >>> УВЕДОМЛЕНИЕ: [{}:{}] {}",
                    workerId, task.getRecipientType(), task.getRecipientId(), task.getMessage());

            taskProcessor.markSent(task);
            log.info("[Worker-{}] Задача id={} выполнена успешно", workerId, task.getId());
            return true;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            taskProcessor.markPending(task);
            return false;
        } catch (Exception e) {
            log.error("[Worker-{}] Ошибка обработки задачи id={}: {}", workerId, task.getId(), e.getMessage());
            taskProcessor.markFailed(task);
            return true;
        }
    }
}
