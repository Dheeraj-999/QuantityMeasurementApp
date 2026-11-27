
package com.quantitymeasurement;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuantityCentralizationTest {

    @Test
    void shouldAddQuantitiesUsingDifferentUnits() {
        Quantity<LengthUnit> first =
                new Quantity<>(1.0, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(12.0, LengthUnit.INCHES);

        Quantity<LengthUnit> result = first.add(second);

        assertEquals(2.0, result.getValue(), 0.0001);
        assertEquals(LengthUnit.FEET, result.getUnit());
    }

    @Test
    void shouldSubtractQuantitiesUsingDifferentUnits() {
        Quantity<LengthUnit> first =
                new Quantity<>(10.0, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(6.0, LengthUnit.INCHES);

        Quantity<LengthUnit> result = first.subtract(second);

        assertEquals(9.5, result.getValue(), 0.0001);
    }

    @Test
    void shouldDivideQuantitiesUsingDifferentUnits() {
        Quantity<LengthUnit> first =
                new Quantity<>(24.0, LengthUnit.INCHES);
        Quantity<LengthUnit> second =
                new Quantity<>(2.0, LengthUnit.FEET);

        assertEquals(1.0, first.divide(second), 0.0001);
    }

    @Test
    void shouldRejectNullOperandForAddition() {
        Quantity<LengthUnit> quantity =
                new Quantity<>(10.0, LengthUnit.FEET);

        assertThrows(IllegalArgumentException.class,
                () -> quantity.add(null));
    }

    @Test
    void shouldRejectNullOperandForSubtraction() {
        Quantity<LengthUnit> quantity =
                new Quantity<>(10.0, LengthUnit.FEET);

        assertThrows(IllegalArgumentException.class,
                () -> quantity.subtract(null));
    }

    @Test
    void shouldRejectNullOperandForDivision() {
        Quantity<LengthUnit> quantity =
                new Quantity<>(10.0, LengthUnit.FEET);

        assertThrows(IllegalArgumentException.class,
                () -> quantity.divide(null));
    }

    @Test
    void shouldRejectDivisionByZero() {
        Quantity<LengthUnit> first =
                new Quantity<>(10.0, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(0.0, LengthUnit.FEET);

        assertThrows(ArithmeticException.class,
                () -> first.divide(second));
    }

    @Test
    void shouldRejectDifferentMeasurementCategories() {
        Quantity rawLength =
                new Quantity<>(10.0, LengthUnit.FEET);
        Quantity rawWeight =
                new Quantity<>(5.0, WeightUnit.KILOGRAM);

        assertThrows(IllegalArgumentException.class,
                () -> rawLength.add(rawWeight));
    }

    @Test
    void shouldRejectNullTargetUnit() {
        Quantity<LengthUnit> first =
                new Quantity<>(10.0, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(5.0, LengthUnit.FEET);

        assertThrows(IllegalArgumentException.class,
                () -> first.add(second, null));
    }

    @Test
    void shouldNotModifyOriginalQuantities() {
        Quantity<LengthUnit> first =
                new Quantity<>(10.0, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(5.0, LengthUnit.FEET);

        first.subtract(second);

        assertEquals(10.0, first.getValue(), 0.0001);
        assertEquals(5.0, second.getValue(), 0.0001);
    }
}
