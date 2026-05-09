package com.taxi.trip.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class StatsResponse {
    private long tripsToday;
    private BigDecimal averagePrice;
}
