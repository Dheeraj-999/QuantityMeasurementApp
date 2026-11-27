
package com.quantitymeasurement;

// Generic class supporting all measurement categories
public class Quantity<U extends IMeasurable> {

    private final double value;
    private final U unit;

    // Constructor
    public Quantity(double value, U unit) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Value must be finite");
        }

        if (unit == null) {
            throw new IllegalArgumentException("Unit cannot be null");
        }

        this.value = value;
        this.unit = unit;
    }

    // Convert into another unit of the same category
    public Quantity<U> convertTo(U targetUnit) {
        if (targetUnit == null) {
            throw new IllegalArgumentException("Target unit cannot be null");
        }

        double baseValue = unit.convertToBaseUnit(value);
        double convertedValue = targetUnit.convertFromBaseUnit(baseValue);

        return new Quantity<>(convertedValue, targetUnit);
    }

    // Addition: result in the first quantity's unit
    public Quantity<U> add(Quantity<U> other) {
        return add(other, this.unit);
    }

    // Addition: result in the specified target unit
    public Quantity<U> add(Quantity<U> other, U targetUnit) {
        if (other == null) {
            throw new IllegalArgumentException("Other quantity cannot be null");
        }

        if (targetUnit == null) {
            throw new IllegalArgumentException("Target unit cannot be null");
        }

        if (unit.getClass() != other.unit.getClass()) {
            throw new IllegalArgumentException(
                    "Cannot add different measurement categories");
        }

        double firstBase = unit.convertToBaseUnit(value);
        double secondBase = other.unit.convertToBaseUnit(other.value);

        double sum = firstBase + secondBase;

        if (!Double.isFinite(sum)) {
            throw new IllegalArgumentException(
                    "Addition result is outside the supported range");
        }

        double result = targetUnit.convertFromBaseUnit(sum);

        return new Quantity<>(result, targetUnit);
    }

    /**
     * Subtracts another quantity from this quantity.
     * Result is returned in this quantity's unit.
     */
    public Quantity<U> subtract(Quantity<U> other) {
        return subtract(other, this.unit);
    }

    /**
     * Subtracts another quantity and returns the result
     * in the specified target unit.
     */
    public Quantity<U> subtract(Quantity<U> other, U targetUnit) {
        if (other == null) {
            throw new IllegalArgumentException("Other quantity cannot be null");
        }

        if (targetUnit == null) {
            throw new IllegalArgumentException("Target unit cannot be null");
        }

        if (unit.getClass() != other.unit.getClass()
                || unit.getClass() != targetUnit.getClass()) {
            throw new IllegalArgumentException(
                    "Cannot subtract different measurement categories");
        }

        double firstBase = unit.convertToBaseUnit(value);
        double secondBase = other.unit.convertToBaseUnit(other.value);

        double difference = firstBase - secondBase;

        if (!Double.isFinite(difference)) {
            throw new IllegalArgumentException(
                    "Subtraction result is outside the supported range");
        }

        double result = targetUnit.convertFromBaseUnit(difference);

        if (!Double.isFinite(result)) {
            throw new IllegalArgumentException(
                    "Subtraction result is outside the supported range");
        }

        result = Math.round(result * 100.0) / 100.0;

        return new Quantity<>(result, targetUnit);
    }

    /**
     * Divides this quantity by another quantity.
     * Returns a dimensionless ratio.
     */
    public double divide(Quantity<U> other) {
        if (other == null) {
            throw new IllegalArgumentException("Other quantity cannot be null");
        }

        if (unit.getClass() != other.unit.getClass()) {
            throw new IllegalArgumentException(
                    "Cannot divide different measurement categories");
        }

        double firstBase = unit.convertToBaseUnit(value);
        double secondBase = other.unit.convertToBaseUnit(other.value);

        if (secondBase == 0.0) {
            throw new ArithmeticException("Cannot divide by zero");
        }

        double result = firstBase / secondBase;

        if (!Double.isFinite(result)) {
            throw new ArithmeticException("Division result is outside the supported range");
        }

        return result;
    }

    public double getValue() {
        return value;
    }

    public U getUnit() {
        return unit;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Quantity<?> other = (Quantity<?>) obj;

        if (unit.getClass() != other.unit.getClass()) {
            return false;
        }

        double thisBase = unit.convertToBaseUnit(value);
        double otherBase = other.unit.convertToBaseUnit(other.value);

        return Double.compare(thisBase, otherBase) == 0;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(unit.convertToBaseUnit(value));
    }

    @Override
    public String toString() {
        return value + " " + unit.getUnitName();
    }
}
