package com.taxi.trip.controller;

import com.taxi.trip.dto.StatsResponse;
import com.taxi.trip.dto.TripRatingRequest;
import com.taxi.trip.dto.TripRequest;
import com.taxi.trip.dto.TripStatusRequest;
import com.taxi.trip.model.Trip;
import com.taxi.trip.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @PostMapping
    public ResponseEntity<Trip> createTrip(@Valid @RequestBody TripRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tripService.createTrip(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Trip> getById(@PathVariable Long id) {
        return ResponseEntity.ok(tripService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<Trip>> getByPassenger(@RequestParam("passenger_id") Long passengerId) {
        return ResponseEntity.ok(tripService.getByPassenger(passengerId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Trip> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody TripStatusRequest request) {
        return ResponseEntity.ok(tripService.updateStatus(id, request));
    }

    @PostMapping("/{id}/rating")
    public ResponseEntity<Trip> rateTrip(
            @PathVariable Long id,
            @Valid @RequestBody TripRatingRequest request) {
        return ResponseEntity.ok(tripService.rateTrip(id, request));
    }

    @GetMapping("/stats")
    public ResponseEntity<StatsResponse> getStats() {
        return ResponseEntity.ok(tripService.getStats());
    }
}
