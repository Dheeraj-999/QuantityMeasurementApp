package com.quantitymeasurement;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TemperatureUnitTest {

    private static final double DELTA = 1.0e-9;

    @Test
    void shouldConvertBetweenCelsiusFahrenheitAndKelvin() {
        assertEquals(212.0,
                new Quantity<>(100.0, TemperatureUnit.CELSIUS)
                        .convertTo(TemperatureUnit.FAHRENHEIT).getValue(),
                DELTA);
        assertEquals(0.0,
                new Quantity<>(32.0, TemperatureUnit.FAHRENHEIT)
                        .convertTo(TemperatureUnit.CELSIUS).getValue(),
                DELTA);
        assertEquals(273.15,
                new Quantity<>(0.0, TemperatureUnit.CELSIUS)
                        .convertTo(TemperatureUnit.KELVIN).getValue(),
                DELTA);
        assertEquals(0.0,
                new Quantity<>(273.15, TemperatureUnit.KELVIN)
                        .convertTo(TemperatureUnit.CELSIUS).getValue(),
                DELTA);
        assertEquals(32.0,
                new Quantity<>(273.15, TemperatureUnit.KELVIN)
                        .convertTo(TemperatureUnit.FAHRENHEIT).getValue(),
                DELTA);
    }

    @Test
    void shouldHandleTemperatureConversionEdgeCases() {
        assertEquals(-40.0,
                new Quantity<>(-40.0, TemperatureUnit.CELSIUS)
                        .convertTo(TemperatureUnit.FAHRENHEIT).getValue(),
                DELTA);
        assertEquals(0.0,
                new Quantity<>(-273.15, TemperatureUnit.CELSIUS)
                        .convertTo(TemperatureUnit.KELVIN).getValue(),
                DELTA);
        assertEquals(1000.0,
                new Quantity<>(1000.0, TemperatureUnit.CELSIUS)
                        .convertTo(TemperatureUnit.CELSIUS).getValue(),
                DELTA);
    }

    @Test
    void shouldCompareEquivalentTemperaturesAcrossUnits() {
        Quantity<TemperatureUnit> celsius =
                new Quantity<>(100.0, TemperatureUnit.CELSIUS);
        Quantity<TemperatureUnit> fahrenheit =
                new Quantity<>(212.0, TemperatureUnit.FAHRENHEIT);
        Quantity<TemperatureUnit> kelvin =
                new Quantity<>(373.15, TemperatureUnit.KELVIN);

        assertTrue(celsius.equals(fahrenheit));
        assertTrue(fahrenheit.equals(kelvin));
        assertTrue(celsius.equals(kelvin));
        assertEquals(celsius.hashCode(), fahrenheit.hashCode());
        assertFalse(celsius.equals(
                new Quantity<>(99.0, TemperatureUnit.CELSIUS)));
        assertFalse(celsius.equals(
                new Quantity<>(100.0, LengthUnit.FEET)));
        assertFalse(celsius.equals(null));
    }

    @Test
    void shouldRejectEveryArithmeticOperationForAbsoluteTemperatures() {
        Quantity<TemperatureUnit> first =
                new Quantity<>(100.0, TemperatureUnit.CELSIUS);
        Quantity<TemperatureUnit> second =
                new Quantity<>(50.0, TemperatureUnit.CELSIUS);

        UnsupportedOperationException addition = assertThrows(
                UnsupportedOperationException.class,
                () -> first.add(second));
        UnsupportedOperationException subtraction = assertThrows(
                UnsupportedOperationException.class,
                () -> first.subtract(second));
        UnsupportedOperationException division = assertThrows(
                UnsupportedOperationException.class,
                () -> first.divide(second));

        assertTrue(addition.getMessage().contains("Temperature"));
        assertTrue(subtraction.getMessage().contains("arithmetic operations"));
        assertTrue(division.getMessage().contains("absolute temperature"));
    }

    @Test
    void shouldExposeArithmeticCapabilitiesAndConversionMetadata() {
        assertFalse(TemperatureUnit.CELSIUS.supportsAddition());
        assertFalse(TemperatureUnit.FAHRENHEIT.supportsSubtraction());
        assertFalse(TemperatureUnit.KELVIN.supportsDivision());
        assertEquals(1.0, TemperatureUnit.CELSIUS.getConversionFactor());
        assertEquals("KELVIN", TemperatureUnit.KELVIN.getUnitName());
        assertThrows(UnsupportedOperationException.class,
                () -> TemperatureUnit.CELSIUS.validateOperationSupport("ADD"));
    }

    @Test
    void shouldRejectNullUnitsAndNonFiniteValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new Quantity<>(100.0, null));
        assertThrows(IllegalArgumentException.class,
                () -> TemperatureUnit.CELSIUS.convertToBaseUnit(Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> TemperatureUnit.KELVIN.convertFromBaseUnit(Double.POSITIVE_INFINITY));
    }
}
