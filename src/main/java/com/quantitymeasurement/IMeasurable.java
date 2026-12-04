package com.quantitymeasurement;

// Common interface for all measurement units
public interface IMeasurable {

    // Returns the conversion factor relative to the base unit
    double getConversionFactor();

    // Converts a value into the base unit
    double convertToBaseUnit(double value);

    // Converts a base unit value into this unit
    double convertFromBaseUnit(double baseValue);

    // Returns the readable unit name
    String getUnitName();

    default SupportsArithmetic supportsArithmetic() {
        return () -> true;
    }

    default boolean supportsAddition() {
        return supportsArithmetic().isSupported();
    }

    default boolean supportsSubtraction() {
        return supportsArithmetic().isSupported();
    }

    default boolean supportsDivision() {
        return supportsArithmetic().isSupported();
    }

    default void validateOperationSupport(String operation) {
    }

    default boolean hasEquivalentBaseValue(double first, double second) {
        return Double.compare(first, second) == 0;
    }

    default int hashCodeForBaseValue(double baseValue) {
        return Double.hashCode(baseValue);
    }
}