package com.taxi.user.controller;

import com.taxi.user.dto.DriverRequest;
import com.taxi.user.dto.DriverStatusRequest;
import com.taxi.user.model.Driver;
import com.taxi.user.service.DriverService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    @PostMapping
    public ResponseEntity<Driver> register(@Valid @RequestBody DriverRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(driverService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Driver> getById(@PathVariable Long id) {
        return ResponseEntity.ok(driverService.getById(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Driver> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody DriverStatusRequest request) {
        return ResponseEntity.ok(driverService.updateStatus(id, request));
    }

    @GetMapping("/available")
    public ResponseEntity<?> getAvailable() {
        return ResponseEntity.ok(driverService.getAvailableDrivers());
    }

    @PostMapping("/assign")
    public ResponseEntity<Driver> assign() {
        return ResponseEntity.ok(driverService.assignDriver());
    }

    @PatchMapping("/{id}/rating")
    public ResponseEntity<Void> updateRating(@PathVariable Long id, @RequestParam Double rating) {
        driverService.updateRating(id, rating);
        return ResponseEntity.ok().build();
    }
}
