package com.quantitymeasurement;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SupportsArithmeticTest {

    @Test
    void shouldEvaluateArithmeticCapabilityLambda() {
        SupportsArithmetic supported = () -> true;
        SupportsArithmetic unsupported = () -> false;

        assertTrue(supported.isSupported());
        assertFalse(unsupported.isSupported());
    }
}
