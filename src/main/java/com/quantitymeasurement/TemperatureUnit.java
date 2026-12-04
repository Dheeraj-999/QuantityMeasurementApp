package com.quantitymeasurement;

import java.util.Locale;
import java.util.function.DoubleUnaryOperator;

public enum TemperatureUnit implements IMeasurable {

    CELSIUS(value -> value, value -> value),
    FAHRENHEIT(value -> (value - 32.0) * 5.0 / 9.0,
            value -> value * 9.0 / 5.0 + 32.0),
    KELVIN(value -> value - 273.15, value -> value + 273.15);

    private static final double EQUALITY_TOLERANCE = 1.0e-9;

    private final DoubleUnaryOperator toCelsius;
    private final DoubleUnaryOperator fromCelsius;
    private final SupportsArithmetic arithmeticSupport = () -> false;

    TemperatureUnit(
            DoubleUnaryOperator toCelsius,
            DoubleUnaryOperator fromCelsius) {
        this.toCelsius = toCelsius;
        this.fromCelsius = fromCelsius;
    }

    @Override
    public double getConversionFactor() {
        return 1.0;
    }

    @Override
    public double convertToBaseUnit(double value) {
        validateFinite(value, "Temperature value");
        return validateFinite(toCelsius.applyAsDouble(value), "Converted value");
    }

    @Override
    public double convertFromBaseUnit(double baseValue) {
        validateFinite(baseValue, "Base unit value");
        return validateFinite(fromCelsius.applyAsDouble(baseValue), "Converted value");
    }

    @Override
    public String getUnitName() {
        return name();
    }

    @Override
    public SupportsArithmetic supportsArithmetic() {
        return arithmeticSupport;
    }

    @Override
    public void validateOperationSupport(String operation) {
        String operationName = operation == null
                ? "requested"
                : operation.toLowerCase(Locale.ROOT);
        throw new UnsupportedOperationException(
                "Temperature does not support arithmetic operations on absolute "
                        + "temperature values (requested: " + operationName + ")");
    }

    @Override
    public boolean hasEquivalentBaseValue(double first, double second) {
        double scale = Math.max(1.0, Math.max(Math.abs(first), Math.abs(second)));
        return Math.abs(first - second) <= EQUALITY_TOLERANCE * scale;
    }

    @Override
    public int hashCodeForBaseValue(double baseValue) {
        return TemperatureUnit.class.hashCode();
    }

    private static double validateFinite(double value, String description) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(description + " must be finite");
        }
        return value;
    }
}
