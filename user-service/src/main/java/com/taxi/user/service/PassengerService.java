package com.taxi.user.service;

import com.taxi.user.dto.PassengerRequest;
import com.taxi.user.model.Passenger;
import com.taxi.user.repository.PassengerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PassengerService {

    private final PassengerRepository passengerRepository;

    public Passenger create(PassengerRequest request) {
        if (passengerRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Пассажир с таким email уже существует");
        }
        Passenger passenger = Passenger.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .build();
        return passengerRepository.save(passenger);
    }

    public Passenger getById(Long id) {
        return passengerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пассажир не найден: " + id));
    }

    public boolean exists(Long id) {
        return passengerRepository.existsById(id);
    }
}
