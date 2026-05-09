package com.taxi.notification.service;

import com.taxi.notification.dto.NotificationRequest;
import com.taxi.notification.model.NotificationTask;
import com.taxi.notification.model.RecipientType;
import com.taxi.notification.model.TaskStatus;
import com.taxi.notification.repository.NotificationTaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationTaskRepository repository;

    public NotificationTask create(NotificationRequest request) {
        NotificationTask task = NotificationTask.builder()
                .tripId(request.getTripId())
                .recipientType(RecipientType.valueOf(request.getRecipientType()))
                .recipientId(request.getRecipientId())
                .message(request.getMessage())
                .status(TaskStatus.PENDING)
                .attempts(0)
                .build();

        task = repository.save(task);
        log.info("Задача создана: id={}, trip={}", task.getId(), task.getTripId());
        return task;
    }

    public List<NotificationTask> getByTripId(Long tripId) {
        return repository.findByTripIdOrderByCreatedAtDesc(tripId);
    }
}
