package com.taxi.trip.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TripRatingRequest {
    @NotNull @Min(1) @Max(5)
    private Integer rating;
}
