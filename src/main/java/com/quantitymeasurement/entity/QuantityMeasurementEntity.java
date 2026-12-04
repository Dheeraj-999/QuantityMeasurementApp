package com.quantitymeasurement.entity;

import java.time.Instant;

/**
 * Persisted operation result; id zero identifies a pending insert.
 */
public record QuantityMeasurementEntity(
        long id,
        String operation,
        double value,
        String unitName,
        Instant createdAt) {

    public QuantityMeasurementEntity(
            long id, String operation, double value, String unitName) {
        this(id, operation, value, unitName,
                id == 0 ? null : Instant.now());
    }

    public QuantityMeasurementEntity {
        if (id < 0) {
            throw new IllegalArgumentException("Id cannot be negative");
        }
        if (id > 0 && createdAt == null) {
            throw new IllegalArgumentException(
                    "Persisted measurements require a creation time");
        }
        if (operation == null || operation.isBlank()) {
            throw new IllegalArgumentException("Operation cannot be blank");
        }
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Value must be finite");
        }
        if (unitName == null || unitName.isBlank()) {
            throw new IllegalArgumentException("Unit name cannot be blank");
        }
        operation = operation.trim();
        unitName = unitName.trim();
    }

    public static QuantityMeasurementEntity pending(
            String operation, double value, String unitName) {
        return new QuantityMeasurementEntity(
                0, operation, value, unitName, null);
    }
}
