
package com.quantitymeasurement;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuantityArithmeticTest {

    // SUBTRACTION TESTS

    @Test
    void shouldSubtractSameLengthUnits() {
        Quantity<LengthUnit> first =
                new Quantity<>(10, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(4, LengthUnit.FEET);

        assertEquals(6.0, first.subtract(second).getValue(), 0.001);
    }

    @Test
    void shouldSubtractDifferentLengthUnits() {
        Quantity<LengthUnit> first =
                new Quantity<>(1, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(6, LengthUnit.INCHES);

        assertEquals(0.5, first.subtract(second).getValue(), 0.001);
    }

    @Test
    void shouldSubtractUsingTargetUnit() {
        Quantity<LengthUnit> first =
                new Quantity<>(1, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(6, LengthUnit.INCHES);

        assertEquals(6.0,
                first.subtract(second, LengthUnit.INCHES).getValue(), 0.001);
    }

    @Test
    void shouldSubtractWeightUnits() {
        Quantity<WeightUnit> first =
                new Quantity<>(1, WeightUnit.KILOGRAM);
        Quantity<WeightUnit> second =
                new Quantity<>(500, WeightUnit.GRAM);

        assertEquals(0.5, first.subtract(second).getValue(), 0.001);
    }

    @Test
    void shouldSubtractVolumeUnits() {
        Quantity<VolumeUnit> first =
                new Quantity<>(1, VolumeUnit.LITRE);
        Quantity<VolumeUnit> second =
                new Quantity<>(500, VolumeUnit.MILLILITRE);

        assertEquals(0.5, first.subtract(second).getValue(), 0.001);
    }

    @Test
    void shouldAllowNegativeSubtractionResult() {
        Quantity<LengthUnit> first =
                new Quantity<>(2, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(5, LengthUnit.FEET);

        assertEquals(-3.0, first.subtract(second).getValue(), 0.001);
    }

    @Test
    void shouldReturnZeroWhenSubtractingEqualQuantities() {
        Quantity<WeightUnit> first =
                new Quantity<>(5, WeightUnit.KILOGRAM);
        Quantity<WeightUnit> second =
                new Quantity<>(5, WeightUnit.KILOGRAM);

        assertEquals(0.0, first.subtract(second).getValue(), 0.001);
    }

    @Test
    void subtractionShouldNotModifyOriginalQuantities() {
        Quantity<LengthUnit> first =
                new Quantity<>(10, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(4, LengthUnit.FEET);

        first.subtract(second);

        assertEquals(10.0, first.getValue());
        assertEquals(4.0, second.getValue());
    }

    @Test
    void shouldThrowExceptionForNullSubtractionQuantity() {
        Quantity<LengthUnit> first =
                new Quantity<>(10, LengthUnit.FEET);

        assertThrows(IllegalArgumentException.class,
                () -> first.subtract(null));
    }

    @Test
    void shouldThrowExceptionForNullTargetUnit() {
        Quantity<LengthUnit> first =
                new Quantity<>(10, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(5, LengthUnit.FEET);

        assertThrows(IllegalArgumentException.class,
                () -> first.subtract(second, null));
    }

    // DIVISION TESTS

    @Test
    void shouldDivideSameLengthUnits() {
        Quantity<LengthUnit> first =
                new Quantity<>(10, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(2, LengthUnit.FEET);

        assertEquals(5.0, first.divide(second), 0.001);
    }

    @Test
    void shouldDivideDifferentLengthUnits() {
        Quantity<LengthUnit> first =
                new Quantity<>(1, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(6, LengthUnit.INCHES);

        assertEquals(2.0, first.divide(second), 0.001);
    }

    @Test
    void shouldDivideWeightUnits() {
        Quantity<WeightUnit> first =
                new Quantity<>(1, WeightUnit.KILOGRAM);
        Quantity<WeightUnit> second =
                new Quantity<>(500, WeightUnit.GRAM);

        assertEquals(2.0, first.divide(second), 0.001);
    }

    @Test
    void shouldDivideVolumeUnits() {
        Quantity<VolumeUnit> first =
                new Quantity<>(1, VolumeUnit.LITRE);
        Quantity<VolumeUnit> second =
                new Quantity<>(250, VolumeUnit.MILLILITRE);

        assertEquals(4.0, first.divide(second), 0.001);
    }

    @Test
    void shouldReturnFractionForDivision() {
        Quantity<LengthUnit> first =
                new Quantity<>(2, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(4, LengthUnit.FEET);

        assertEquals(0.5, first.divide(second), 0.001);
    }

    @Test
    void shouldThrowExceptionWhenDividingByZero() {
        Quantity<LengthUnit> first =
                new Quantity<>(10, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(0, LengthUnit.FEET);

        assertThrows(ArithmeticException.class,
                () -> first.divide(second));
    }

    @Test
    void shouldThrowExceptionForNullDivisionQuantity() {
        Quantity<LengthUnit> first =
                new Quantity<>(10, LengthUnit.FEET);

        assertThrows(IllegalArgumentException.class,
                () -> first.divide(null));
    }

    @Test
    void divisionShouldNotModifyOriginalQuantities() {
        Quantity<WeightUnit> first =
                new Quantity<>(10, WeightUnit.KILOGRAM);
        Quantity<WeightUnit> second =
                new Quantity<>(2, WeightUnit.KILOGRAM);

        first.divide(second);

        assertEquals(10.0, first.getValue());
        assertEquals(2.0, second.getValue());
    }

    @Test
    void shouldSupportSubtractionAndDivisionChaining() {
        Quantity<LengthUnit> first =
                new Quantity<>(10, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(4, LengthUnit.FEET);
        Quantity<LengthUnit> third =
                new Quantity<>(2, LengthUnit.FEET);

        double result = first.subtract(second).divide(third);

        assertEquals(3.0, result, 0.001);
    }

    @Test
    void shouldSupportAdditionAndSubtractionTogether() {
        Quantity<LengthUnit> first =
                new Quantity<>(10, LengthUnit.FEET);
        Quantity<LengthUnit> second =
                new Quantity<>(5, LengthUnit.FEET);

        Quantity<LengthUnit> result =
                first.add(second).subtract(second);

        assertEquals(10.0, result.getValue(), 0.001);
    }
}
