package com.quantitymeasurement.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * Two measurements supplied to comparison and arithmetic endpoints.
 */
public record QuantityPairRequest(
        @NotNull @Valid QuantityDTO first,
        @NotNull @Valid QuantityDTO second) {
}
