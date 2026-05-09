package com.taxi.user.service;

import com.taxi.user.dto.DriverRequest;
import com.taxi.user.dto.DriverStatusRequest;
import com.taxi.user.model.Driver;
import com.taxi.user.model.DriverStatus;
import com.taxi.user.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;

    @CacheEvict(value = "availableDrivers", allEntries = true)
    public Driver create(DriverRequest request) {
        if (driverRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Водитель с таким email уже существует");
        }
        if (driverRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            throw new IllegalArgumentException("Водитель с таким номером лицензии уже существует");
        }
        Driver driver = Driver.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .licenseNumber(request.getLicenseNumber())
                .status(DriverStatus.OFFLINE)
                .rating(0.0)
                .build();
        return driverRepository.save(driver);
    }

    public Driver getById(Long id) {
        return driverRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Водитель не найден: " + id));
    }

    @CacheEvict(value = "availableDrivers", allEntries = true)
    public Driver updateStatus(Long id, DriverStatusRequest request) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Водитель не найден: " + id));
        driver.setStatus(request.getStatus());
        return driverRepository.save(driver);
    }

    @Cacheable(value = "availableDrivers")
    public List<Driver> getAvailableDrivers() {
        return driverRepository.findByStatus(DriverStatus.AVAILABLE);
    }

    @Transactional
    @CacheEvict(value = "availableDrivers", allEntries = true)
    public Driver assignDriver() {
        List<Driver> available = driverRepository.findAvailableDriversForUpdate();
        if (available.isEmpty()) {
            throw new IllegalStateException("Нет доступных водителей");
        }
        Driver driver = available.get(0);
        driver.setStatus(DriverStatus.BUSY);
        return driverRepository.save(driver);
    }

    @CacheEvict(value = "availableDrivers", allEntries = true)
    @Transactional
    public void updateRating(Long id, Double newRating) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Водитель не найден: " + id));
        driver.setRating(newRating);
        driverRepository.save(driver);
    }
}
