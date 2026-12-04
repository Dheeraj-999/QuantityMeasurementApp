
package com.quantitymeasurement;

// Generic class supporting all measurement categories
public class Quantity<U extends IMeasurable> {

    private final double value;
    private final U unit;

    // UC13: Centralized arithmetic operation enum
    private enum ArithmeticOperation {

        ADD {
            @Override
            double compute(double first, double second) {
                return first + second;
            }
        },

        SUBTRACT {
            @Override
            double compute(double first, double second) {
                return first - second;
            }
        },

        DIVIDE {
            @Override
            double compute(double first, double second) {
                if (second == 0.0) {
                    throw new ArithmeticException("Cannot divide by zero");
                }
                return first / second;
            }
        };

        abstract double compute(double first, double second);
    }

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

        if (unit.getClass() != targetUnit.getClass()) {
            throw new IllegalArgumentException("Different measurement categories");
        }

        double baseValue = unit.convertToBaseUnit(value);
        double convertedValue = targetUnit.convertFromBaseUnit(baseValue);

        return new Quantity<>(convertedValue, targetUnit);
    }

    // Centralized arithmetic validation, including unit-specific capabilities.
    private void validateArithmeticOperands(
            Quantity<U> other,
            U targetUnit,
            boolean targetUnitRequired,
            ArithmeticOperation operation) {

        if (other == null) {
            throw new IllegalArgumentException("Other quantity cannot be null");
        }

        if (!Double.isFinite(value) || !Double.isFinite(other.value)) {
            throw new IllegalArgumentException("Values must be finite");
        }

        if (unit.getClass() != other.unit.getClass()) {
            throw new IllegalArgumentException(
                    "Cannot perform arithmetic on different measurement categories");
        }

        if (targetUnitRequired) {
            if (targetUnit == null) {
                throw new IllegalArgumentException("Target unit cannot be null");
            }

            if (unit.getClass() != targetUnit.getClass()) {
                throw new IllegalArgumentException(
                        "Target unit belongs to a different measurement category");
            }
        }

        unit.validateOperationSupport(operation.name());
        other.unit.validateOperationSupport(operation.name());
        if (targetUnitRequired) {
            targetUnit.validateOperationSupport(operation.name());
        }
    }

    // UC13: Centralized arithmetic and base-unit conversion helper
    private double performBaseArithmetic(
            Quantity<U> other, ArithmeticOperation operation) {

        double firstBase = unit.convertToBaseUnit(value);
        double secondBase = other.unit.convertToBaseUnit(other.value);

        double result = operation.compute(firstBase, secondBase);

        if (!Double.isFinite(result)) {
            throw new ArithmeticException(
                    "Arithmetic result is outside the supported range");
        }

        return result;
    }

    // UC13: Addition in the first quantity's unit
    public Quantity<U> add(Quantity<U> other) {
        return add(other, this.unit);
    }

    // UC13: Addition in the specified target unit
    public Quantity<U> add(Quantity<U> other, U targetUnit) {

        validateArithmeticOperands(
                other, targetUnit, true, ArithmeticOperation.ADD);

        double baseResult =
                performBaseArithmetic(other, ArithmeticOperation.ADD);

        double result = targetUnit.convertFromBaseUnit(baseResult);

        if (!Double.isFinite(result)) {
            throw new ArithmeticException(
                    "Addition result is outside the supported range");
        }

        return new Quantity<>(result, targetUnit);
    }

    // UC13: Subtraction in the first quantity's unit
    public Quantity<U> subtract(Quantity<U> other) {
        return subtract(other, this.unit);
    }

    // UC13: Subtraction in the specified target unit
    public Quantity<U> subtract(Quantity<U> other, U targetUnit) {

        validateArithmeticOperands(
                other, targetUnit, true, ArithmeticOperation.SUBTRACT);

        double baseResult =
                performBaseArithmetic(other, ArithmeticOperation.SUBTRACT);

        double result = targetUnit.convertFromBaseUnit(baseResult);

        if (!Double.isFinite(result)) {
            throw new ArithmeticException(
                    "Subtraction result is outside the supported range");
        }

        result = Math.round(result * 100.0) / 100.0;

        return new Quantity<>(result, targetUnit);
    }

    // UC13: Division returns a dimensionless ratio
    public double divide(Quantity<U> other) {

        validateArithmeticOperands(
                other, null, false, ArithmeticOperation.DIVIDE);

        return performBaseArithmetic(other, ArithmeticOperation.DIVIDE);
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

        return unit.hasEquivalentBaseValue(thisBase, otherBase);
    }

    @Override
    public int hashCode() {
        return unit.hashCodeForBaseValue(unit.convertToBaseUnit(value));
    }

    @Override
    public String toString() {
        return value + " " + unit.getUnitName();
    }
}
