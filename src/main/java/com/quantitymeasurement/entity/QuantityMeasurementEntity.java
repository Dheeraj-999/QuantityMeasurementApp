package com.quantitymeasurement.entity;

public record QuantityMeasurementEntity(
        long id,
        String operation,
        double value,
        String unitName) {

    public QuantityMeasurementEntity {
        if (id < 0) {
            throw new IllegalArgumentException("Id cannot be negative");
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
        return new QuantityMeasurementEntity(0, operation, value, unitName);
    }
}
