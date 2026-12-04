package com.quantitymeasurement;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

class QuantityMeasurementAppLayeredTest {

    @Test
    void shouldRunDemonstrationsThroughTheApplicationEntryPoint() {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(output));

            QuantityMeasurementApp.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String result = output.toString();
        assertTrue(result.contains("=== LENGTH MEASUREMENTS ==="));
        assertTrue(result.contains("=== TEMPERATURE MEASUREMENTS ==="));
        assertTrue(result.contains("2.0 FEET"));
        assertTrue(result.contains("does not support arithmetic"));
    }
}
