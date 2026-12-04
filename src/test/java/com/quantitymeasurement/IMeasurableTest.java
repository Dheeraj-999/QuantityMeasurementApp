package com.quantitymeasurement;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IMeasurableTest {

    @Test
    void shouldKeepArithmeticEnabledByDefaultForExistingUnits() {
        assertTrue(LengthUnit.FEET.supportsAddition());
        assertTrue(WeightUnit.KILOGRAM.supportsSubtraction());
        assertTrue(VolumeUnit.LITRE.supportsDivision());
        assertDoesNotThrow(
                () -> LengthUnit.FEET.validateOperationSupport("ADD"));
    }
}
