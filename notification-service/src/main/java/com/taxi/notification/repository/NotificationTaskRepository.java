package com.taxi.notification.repository;

import com.taxi.notification.model.NotificationTask;
import com.taxi.notification.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NotificationTaskRepository extends JpaRepository<NotificationTask, Long> {

    List<NotificationTask> findByTripIdOrderByCreatedAtDesc(Long tripId);

    @Query(value = """
            SELECT * FROM notification_tasks
            WHERE status = 'PENDING' AND attempts < :maxAttempts
            ORDER BY created_at ASC
            LIMIT 1
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<NotificationTask> findNextPendingTask(@Param("maxAttempts") int maxAttempts);

    @Modifying
    @Query("UPDATE NotificationTask t SET t.status = :status WHERE t.id = :id")
    void updateStatus(@Param("id") Long id, @Param("status") TaskStatus status);
}
