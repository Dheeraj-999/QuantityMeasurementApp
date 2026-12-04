package com.quantitymeasurement.dto;

import java.time.Instant;

public record MeasurementHistoryResponse(
        long id,
        String operation,
        double value,
        String unitName,
        Instant createdAt) {
}
