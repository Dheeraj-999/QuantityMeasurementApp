package com.quantitymeasurement.controller;

import com.quantitymeasurement.dto.QuantityDTO;
import com.quantitymeasurement.mapping.QuantityMeasurementMapper;
import com.quantitymeasurement.repository.InMemoryQuantityMeasurementRepository;
import com.quantitymeasurement.service.QuantityMeasurementServiceImpl;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuantityMeasurementControllerTest {

    private final QuantityMeasurementController controller =
            new QuantityMeasurementController(
                    new QuantityMeasurementServiceImpl(
                            new InMemoryQuantityMeasurementRepository()),
                    new QuantityMeasurementMapper());

    @Test
    void shouldHandleComparisonConversionAndArithmeticRequests() {
        QuantityDTO foot = new QuantityDTO(1.0, "FEET");
        QuantityDTO inch = new QuantityDTO(12.0, "INCHES");

        assertTrue(controller.compare(foot, inch));
        assertEquals(new QuantityDTO(12.0, "INCHES"),
                controller.convert(foot, "inches"));
        assertEquals(new QuantityDTO(24.0, "INCHES"),
                controller.add(inch, inch, "INCHES"));
        assertEquals(new QuantityDTO(0.0, "FEET"),
                controller.subtract(foot, inch));
        assertEquals(1.0, controller.divide(foot, inch), 0.0001);
        assertFalse(controller.compare(
                foot, new QuantityDTO(1.0, "KILOGRAM")));
        assertEquals(4, controller.getMeasurementHistory().size());
    }

    @Test
    void shouldSurfaceInvalidInputAndUnsupportedArithmetic() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.convert(
                        new QuantityDTO(1.0, "FEET"), "UNKNOWN"));
        assertThrows(UnsupportedOperationException.class,
                () -> controller.add(
                        new QuantityDTO(20.0, "CELSIUS"),
                        new QuantityDTO(10.0, "CELSIUS")));
        assertTrue(controller.getMeasurementHistory().isEmpty());
    }

    @Test
    void shouldRequireServiceAndMapperDependencies() {
        assertThrows(IllegalArgumentException.class,
                () -> new QuantityMeasurementController(
                        null, new QuantityMeasurementMapper()));
    }
}
