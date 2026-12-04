package com.quantitymeasurement.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * Arithmetic operands; targetUnitName is optional and defaults to the first unit.
 */
public record QuantityArithmeticRequest(
        @NotNull @Valid QuantityDTO first,
        @NotNull @Valid QuantityDTO second,
        String targetUnitName) {
}
