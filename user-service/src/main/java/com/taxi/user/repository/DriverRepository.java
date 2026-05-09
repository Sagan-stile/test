package com.taxi.user.repository;

import com.taxi.user.model.Driver;
import com.taxi.user.model.DriverStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DriverRepository extends JpaRepository<Driver, Long> {

    List<Driver> findByStatus(DriverStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Driver d WHERE d.status = 'AVAILABLE' ORDER BY d.id ASC")
    List<Driver> findAvailableDriversForUpdate();

    boolean existsByEmail(String email);

    boolean existsByLicenseNumber(String licenseNumber);
}
