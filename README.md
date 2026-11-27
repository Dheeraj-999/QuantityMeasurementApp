# Quantity Measurement Application

## Project Overview

The **Quantity Measurement Application** is a Java-based project developed to compare and perform arithmetic operations on different physical measurements.

The project started with basic length measurement and gradually expanded to support multiple measurement categories, unit conversions, equality checks, and arithmetic operations.

It follows an incremental development approach using **Git Flow**, where each use case is implemented separately and integrated into the `develop` branch.

## Technologies Used

- **Java 21** – Core programming language
- **Maven** – Project and dependency management
- **JUnit 5** – Unit testing
- **Git & GitHub** – Version control
- **IntelliJ IDEA** – Development environment

## Measurement Categories

The application supports three measurement categories:

| Category | Supported Units |
|---|---|
| Length | Feet, Inches, Yards, Centimeters |
| Weight | Kilograms, Grams, Pounds |
| Volume | Litres, Millilitres, Gallons |

## Use Case Implementations

### UC1 – Feet Measurement Equality
- Created the basic quantity measurement functionality.
- Compared two feet measurements.
- Implemented equality checking.

### UC2 – Inches Measurement
- Added support for inches.
- Implemented comparison between inch measurements.
- Added feet and inches conversion support.

### UC3 – Generic Length Measurement
- Introduced a generic length measurement structure.
- Created `QuantityLength` and `LengthUnit`.
- Reduced repeated code for different length units.

### UC4 – Additional Length Units
- Added Yards and Centimeters.
- Implemented conversion between supported length units.
- Extended equality testing.

### UC5 – Unit Conversion
- Implemented static and instance conversion methods.
- Allowed measurements to be converted into different units.
- Improved conversion reusability.

### UC6 – Addition of Quantities
- Implemented addition of two measurements.
- Supported addition using objects and raw values.
- Converted measurements to a common base unit before addition.

### UC7 – Addition with Target Unit
- Added support for specifying the result unit.
- Allowed the user to choose the unit in which the addition result is returned.

### UC8 – Conversion Refactoring
- Moved conversion responsibility into the `LengthUnit` enum.
- Improved separation of responsibilities.
- Simplified the quantity conversion logic.

### UC9 – Weight Measurement
- Introduced weight measurement support.
- Added Kilograms, Grams, and Pounds.
- Implemented weight comparison and conversion.

### UC10 – Generic Quantity Class
- Created the `IMeasurable` interface.
- Made measurement units implement the common interface.
- Introduced the generic `Quantity<U extends IMeasurable>` class.
- Reused common functionality for length and weight measurements.
- Reduced code duplication.

### UC11 – Volume Measurement
- Introduced volume measurement support.
- Added Litres, Millilitres, and Gallons.
- Implemented volume comparison and conversion.
- Integrated volume into the generic quantity structure.

### UC12 – Subtraction and Division
- Implemented subtraction of two quantities.
- Supported subtraction with implicit and explicit target units.
- Implemented division between quantities.
- Added division-by-zero handling.
- Supported arithmetic operations across measurement categories.

### UC13 – Centralized Arithmetic Logic (DRY Refactoring)
- Introduced the `ArithmeticOperation` enum for addition, subtraction, and division.
- Centralized operand validation.
- Created a common helper method for arithmetic operations.
- Refactored existing arithmetic methods to reuse common logic.
- Preserved the existing public methods and behavior.
- Added tests for validation, arithmetic operations, and immutability.

## Key Concepts Learned

- Object-Oriented Programming (OOP)
- Classes, Objects, and Enums
- Encapsulation and Abstraction
- Interfaces and Generics
- Unit Conversion
- Method Overloading
- Exception Handling
- JUnit 5 Testing
- Code Reusability
- DRY Principle
- Git Flow and Branch Management

## Project Development Workflow

The project follows Git Flow:

- `main` – Contains the project README and `.gitignore`.
- `develop` – Contains the integrated application code.
- `feature/UCX-*` – Separate feature branches for individual use cases.

Each use case follows these steps:

1. Create a feature branch from `develop`.
2. Implement the required functionality.
3. Write and execute JUnit tests.
4. Update the README.
5. Commit and push the feature branch.
6. Merge the feature branch into `develop`.
7. Run the complete test suite.

## How to Run the Project

Clone the repository:

```bash
git clone https://github.com/Dheeraj-999/QuantityMeasurementApp.git
```

Navigate to the project directory:

```bash
cd QuantityMeasurementApp
```

Switch to the development branch to access the application source code:

```bash
git checkout develop
```

Run all tests:

```bash
mvn clean test
```

Run the application:

```bash
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=com.quantitymeasurement.QuantityMeasurementApp"
```

## Project Progress

**Completed:** UC1 – UC13

**Next:** UC14

## Repository

[GitHub – Quantity Measurement Application](https://github.com/Dheeraj-999/QuantityMeasurementApp)

---

*This project is being developed incrementally to practice Java programming, object-oriented design, unit testing, refactoring, and Git Flow.*