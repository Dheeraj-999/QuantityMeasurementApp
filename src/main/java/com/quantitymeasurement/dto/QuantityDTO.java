package com.quantitymeasurement.dto;

import jakarta.validation.constraints.NotBlank;

public record QuantityDTO(double value, @NotBlank String unitName) {

    public QuantityDTO {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Value must be finite");
        }
        if (unitName == null || unitName.isBlank()) {
            throw new IllegalArgumentException("Unit name cannot be blank");
        }
        unitName = unitName.trim();
    }
}
