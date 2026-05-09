package com.taxi.trip.repository;

import com.taxi.trip.model.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {

    List<Trip> findByPassengerIdOrderByCreatedAtDesc(Long passengerId);

    long countByCreatedAtAfter(LocalDateTime dateTime);

    @Query("SELECT COALESCE(AVG(t.price), 0) FROM Trip t WHERE t.createdAt > :since")
    BigDecimal averagePriceSince(@Param("since") LocalDateTime since);

    @Query("SELECT COALESCE(AVG(t.rating), 0) FROM Trip t WHERE t.driverId = :driverId AND t.rating IS NOT NULL")
    Double averageRatingByDriver(@Param("driverId") Long driverId);
}
