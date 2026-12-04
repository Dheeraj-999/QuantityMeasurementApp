package com.quantitymeasurement.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * A measurement and its requested target unit.
 */
public record QuantityConversionRequest(
        @NotNull @Valid QuantityDTO measurement,
        @NotBlank String targetUnitName) {
}
