
package com.quantitymeasurement;

import com.quantitymeasurement.controller.QuantityMeasurementController;
import com.quantitymeasurement.dto.QuantityDTO;
import com.quantitymeasurement.mapping.QuantityMeasurementMapper;
import com.quantitymeasurement.repository.QuantityMeasurementRepository;
import com.quantitymeasurement.repository.QuantityMeasurementRepositoryFactory;
import com.quantitymeasurement.service.QuantityMeasurementServiceImpl;

public class QuantityMeasurementApp {

    // UC1 compatibility wrapper for Feet measurements
    public class Feet {

        private final QuantityLength quantity;

        public Feet(double value) {
            quantity = new QuantityLength(value, LengthUnit.FEET);
        }

        public double getValue() {
            return quantity.getValue();
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;

            Feet other = (Feet) obj;
            return quantity.equals(other.quantity);
        }

        @Override
        public int hashCode() {
            return quantity.hashCode();
        }
    }

    // UC2 compatibility wrapper for Inches measurements
    public class Inches {

        private final QuantityLength quantity;

        public Inches(double value) {
            quantity = new QuantityLength(value, LengthUnit.INCHES);
        }

        public double getValue() {
            return quantity.getValue();
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;

            Inches other = (Inches) obj;
            return quantity.equals(other.quantity);
        }

        @Override
        public int hashCode() {
            return quantity.hashCode();
        }
    }

    // UC1: Compare two feet measurements
    public static boolean areFeetEqual(double value1, double value2) {
        QuantityMeasurementApp app = new QuantityMeasurementApp();

        Feet feet1 = app.new Feet(value1);
        Feet feet2 = app.new Feet(value2);

        return feet1.equals(feet2);
    }

    // UC2: Compare two inches measurements
    public static boolean areInchesEqual(double value1, double value2) {
        QuantityMeasurementApp app = new QuantityMeasurementApp();

        Inches inches1 = app.new Inches(value1);
        Inches inches2 = app.new Inches(value2);

        return inches1.equals(inches2);
    }

    // UC3: Compare quantities with different units
    public static boolean areQuantitiesEqual(
            double value1, LengthUnit unit1,
            double value2, LengthUnit unit2) {

        QuantityLength quantity1 = new QuantityLength(value1, unit1);
        QuantityLength quantity2 = new QuantityLength(value2, unit2);

        return quantity1.equals(quantity2);
    }

    // UC5: Conversion using raw values
    public static void demonstrateLengthConversion(
            double value, LengthUnit source, LengthUnit target) {

        double result = QuantityLength.convert(value, source, target);

        System.out.println(value + " " + source + " = " + result + " " + target);
    }

    // UC5: Conversion using an existing object
    public static void demonstrateLengthConversion(
            QuantityLength quantity, LengthUnit target) {

        QuantityLength converted = quantity.convertTo(target);

        System.out.println(quantity + " converted to " + converted);
    }

    // Demonstrate equality between two QuantityLength objects
    public static void demonstrateLengthEquality(
            QuantityLength quantity1, QuantityLength quantity2) {

        System.out.println(
                "Are measurements equal? " + quantity1.equals(quantity2));
    }

    // Demonstrate comparison using raw values and units
    public static void demonstrateLengthComparison(
            double value1, LengthUnit unit1,
            double value2, LengthUnit unit2) {

        QuantityLength quantity1 = new QuantityLength(value1, unit1);
        QuantityLength quantity2 = new QuantityLength(value2, unit2);

        demonstrateLengthEquality(quantity1, quantity2);
    }

    public static void main(String[] args) {
        // Select persistence via environment; memory remains the default.
        try (QuantityMeasurementRepository repository =
                     QuantityMeasurementRepositoryFactory
                             .createFromEnvironment()) {
            QuantityMeasurementController controller =
                    new QuantityMeasurementController(
                            new QuantityMeasurementServiceImpl(repository),
                            new QuantityMeasurementMapper());
            runDemo(controller);
        }
    }

    private static void runDemo(
            QuantityMeasurementController controller) {
        QuantityDTO length = new QuantityDTO(1.0, "FEET");
        QuantityDTO lengthEquivalent = new QuantityDTO(12.0, "INCHES");
        demonstrateCategory(controller, "LENGTH", length, lengthEquivalent,
                lengthEquivalent, "INCHES");

        QuantityDTO weight = new QuantityDTO(1.0, "KILOGRAM");
        QuantityDTO weightEquivalent = new QuantityDTO(1000.0, "GRAM");
        demonstrateCategory(controller, "WEIGHT", weight, weightEquivalent,
                new QuantityDTO(500.0, "GRAM"), "GRAM");

        QuantityDTO volume = new QuantityDTO(1.0, "LITRE");
        QuantityDTO volumeEquivalent = new QuantityDTO(1000.0, "MILLILITRE");
        demonstrateCategory(controller, "VOLUME", volume, volumeEquivalent,
                new QuantityDTO(500.0, "MILLILITRE"), "MILLILITRE");

        QuantityDTO temperature = new QuantityDTO(100.0, "CELSIUS");
        QuantityDTO equivalentTemperature =
                new QuantityDTO(212.0, "FAHRENHEIT");
        System.out.println("\n=== TEMPERATURE MEASUREMENTS ===");
        System.out.println("Are measurements equal? "
                + controller.compare(temperature, equivalentTemperature));
        System.out.println("Converted: "
                + format(controller.convert(temperature, "FAHRENHEIT")));
        try {
            controller.add(temperature, new QuantityDTO(50.0, "CELSIUS"));
        } catch (UnsupportedOperationException exception) {
            System.out.println(exception.getMessage());
        }

        System.out.println("\n=== DIFFERENT CATEGORIES ===");
        System.out.println("Are measurements equal? "
                + controller.compare(length, weight));
    }

    private static void demonstrateCategory(
            QuantityMeasurementController controller,
            String category,
            QuantityDTO first,
            QuantityDTO equivalent,
            QuantityDTO second,
            String targetUnit) {
        System.out.println("\n=== " + category + " MEASUREMENTS ===");
        System.out.println("Are measurements equal? "
                + controller.compare(first, equivalent));
        System.out.println("Converted: "
                + format(controller.convert(first, targetUnit)));
        System.out.println("Addition result: "
                + format(controller.add(first, second)));
        System.out.println("Subtraction result: "
                + format(controller.subtract(first, second)));
        System.out.println("Division result: "
                + controller.divide(first, second));
    }

    private static String format(QuantityDTO measurement) {
        return measurement.value() + " " + measurement.unitName();
    }

    // Generic method to demonstrate measurement equality
    public static void demonstrateEquality(
            Quantity<? extends IMeasurable> first,
            Quantity<? extends IMeasurable> second) {

        System.out.println("Are measurements equal? " + first.equals(second));
    }

    // Generic method to demonstrate conversion
    public static <U extends IMeasurable> void demonstrateConversion(
            Quantity<U> quantity, U targetUnit) {

        Quantity<U> converted = quantity.convertTo(targetUnit);

        System.out.println("Original: " + quantity);
        System.out.println("Converted: " + converted);
    }

    // Generic method to demonstrate addition
    public static <U extends IMeasurable> void demonstrateAddition(
            Quantity<U> first, Quantity<U> second) {

        System.out.println("Addition result: " + first.add(second));
    }

    // UC12: Subtraction in the first quantity's unit
    public static <U extends IMeasurable> void demonstrateSubtraction(
            Quantity<U> first, Quantity<U> second) {

        System.out.println("Subtraction result: " + first.subtract(second));
    }

    // UC12: Subtraction in a specified target unit
    public static <U extends IMeasurable> void demonstrateSubtraction(
            Quantity<U> first, Quantity<U> second, U targetUnit) {

        System.out.println(
                "Subtraction in " + targetUnit + ": "
                        + first.subtract(second, targetUnit));
    }

    // UC12: Division returns a dimensionless ratio
    public static <U extends IMeasurable> void demonstrateDivision(
            Quantity<U> first, Quantity<U> second) {

        System.out.println("Division result: " + first.divide(second));
    }
}
