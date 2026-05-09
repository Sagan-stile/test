package com.taxi.trip.service;

import com.taxi.trip.client.NotificationServiceClient;
import com.taxi.trip.client.UserServiceClient;
import com.taxi.trip.dto.StatsResponse;
import com.taxi.trip.dto.TripRatingRequest;
import com.taxi.trip.dto.TripRequest;
import com.taxi.trip.dto.TripStatusRequest;
import com.taxi.trip.model.Trip;
import com.taxi.trip.model.TripStatus;
import com.taxi.trip.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;
    private final UserServiceClient userServiceClient;
    private final NotificationServiceClient notificationClient;

    @Value("${trip.price-per-km:15.0}")
    private double pricePerKm;

    @Value("${trip.base-fare:50.0}")
    private double baseFare;

    @Transactional
    public Trip createTrip(TripRequest request) {
        if (!userServiceClient.passengerExists(request.getPassengerId())) {
            throw new IllegalArgumentException("Пассажир не найден: " + request.getPassengerId());
        }

        Map<String, Object> driver = userServiceClient.assignDriver();
        Long driverId = ((Number) driver.get("id")).longValue();

        BigDecimal price = calculatePrice(request.getOrigin(), request.getDestination());

        Trip trip = Trip.builder()
                .passengerId(request.getPassengerId())
                .driverId(driverId)
                .status(TripStatus.CREATED)
                .origin(request.getOrigin())
                .destination(request.getDestination())
                .price(price)
                .build();

        trip = tripRepository.save(trip);
        log.info("Поездка создана: id={}, водитель={}, цена={}", trip.getId(), driverId, price);

        notificationClient.sendNotification(trip.getId(), "DRIVER", driverId,
                "Вам назначена новая поездка #" + trip.getId());
        notificationClient.sendNotification(trip.getId(), "PASSENGER", request.getPassengerId(),
                "Водитель найден для поездки #" + trip.getId());

        return trip;
    }

    public Trip getById(Long id) {
        return tripRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Поездка не найдена: " + id));
    }

    public List<Trip> getByPassenger(Long passengerId) {
        return tripRepository.findByPassengerIdOrderByCreatedAtDesc(passengerId);
    }

    @Transactional
    public Trip updateStatus(Long id, TripStatusRequest request) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Поездка не найдена: " + id));

        trip.setStatus(request.getStatus());
        trip = tripRepository.save(trip);

        if (request.getStatus() == TripStatus.COMPLETED && trip.getDriverId() != null) {
            userServiceClient.updateDriverStatus(trip.getDriverId(), "AVAILABLE");
        }

        if (trip.getDriverId() != null) {
            notificationClient.sendNotification(trip.getId(), "DRIVER", trip.getDriverId(),
                    "Статус поездки #" + id + " изменён на " + request.getStatus());
        }
        notificationClient.sendNotification(trip.getId(), "PASSENGER", trip.getPassengerId(),
                "Статус поездки #" + id + " изменён на " + request.getStatus());

        return trip;
    }

    @Transactional
    public Trip rateTrip(Long id, TripRatingRequest request) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Поездка не найдена: " + id));

        if (trip.getStatus() != TripStatus.COMPLETED) {
            throw new IllegalStateException("Оценить можно только завершённую поездку");
        }

        trip.setRating(request.getRating());
        trip = tripRepository.save(trip);

        if (trip.getDriverId() != null) {
            Double avgRating = tripRepository.averageRatingByDriver(trip.getDriverId());
            userServiceClient.updateDriverRating(trip.getDriverId(), avgRating);
        }

        return trip;
    }

    public StatsResponse getStats() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        long count = tripRepository.countByCreatedAtAfter(startOfDay);
        BigDecimal avgPrice = tripRepository.averagePriceSince(startOfDay);
        return new StatsResponse(count, avgPrice.setScale(2, RoundingMode.HALF_UP));
    }

    private BigDecimal calculatePrice(String origin, String destination) {
        int distance = Math.abs(origin.hashCode() - destination.hashCode()) % 20 + 1;
        double price = baseFare + distance * pricePerKm;
        return BigDecimal.valueOf(price).setScale(2, RoundingMode.HALF_UP);
    }
}
