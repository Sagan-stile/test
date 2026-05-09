package com.taxi.trip.dto;

import com.taxi.trip.model.TripStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TripStatusRequest {
    @NotNull
    private TripStatus status;
}
