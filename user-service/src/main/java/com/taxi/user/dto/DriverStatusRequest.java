package com.taxi.user.dto;

import com.taxi.user.model.DriverStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DriverStatusRequest {
    @NotNull
    private DriverStatus status;
}
