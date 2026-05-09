package com.taxi.notification.controller;

import com.taxi.notification.dto.NotificationRequest;
import com.taxi.notification.model.NotificationTask;
import com.taxi.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping
    public ResponseEntity<NotificationTask> create(@Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(notificationService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<NotificationTask>> getByTrip(@RequestParam("trip_id") Long tripId) {
        return ResponseEntity.ok(notificationService.getByTripId(tripId));
    }
}
