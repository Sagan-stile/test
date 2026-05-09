package com.taxi.notification.worker;

import com.taxi.notification.model.NotificationTask;
import com.taxi.notification.model.TaskStatus;
import com.taxi.notification.repository.NotificationTaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class TaskProcessor {

    private final NotificationTaskRepository repository;

    @Value("${worker.max-attempts:3}")
    private int maxAttempts;

    @Transactional
    public Optional<NotificationTask> claimNextTask() {
        Optional<NotificationTask> optTask = repository.findNextPendingTask(maxAttempts);
        if (optTask.isPresent()) {
            NotificationTask task = optTask.get();
            task.setStatus(TaskStatus.PROCESSING);
            task.setAttempts(task.getAttempts() + 1);
            repository.save(task);
        }
        return optTask;
    }

    @Transactional
    public void markSent(NotificationTask task) {
        task.setStatus(TaskStatus.SENT);
        repository.save(task);
    }

    @Transactional
    public void markFailed(NotificationTask task) {
        if (task.getAttempts() >= maxAttempts) {
            task.setStatus(TaskStatus.FAILED);
        } else {
            task.setStatus(TaskStatus.PENDING);
        }
        repository.save(task);
    }

    @Transactional
    public void markPending(NotificationTask task) {
        task.setStatus(TaskStatus.PENDING);
        repository.save(task);
    }
}
