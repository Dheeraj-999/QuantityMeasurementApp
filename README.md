
## UC13 – Centralized Arithmetic Logic (DRY Refactoring)

**What I did:**
- Introduced a private `ArithmeticOperation` enum for ADD, SUBTRACT, and DIVIDE.
- Created `validateArithmeticOperands()` to centralize input validation.
- Created `performBaseArithmetic()` to handle common arithmetic logic.
- Refactored addition, subtraction, and division to reuse these helpers.
- Preserved the existing public methods and UC12 behavior.
- Added tests for arithmetic operations, validation, null inputs, and immutability.

**What I learned:**
- DRY (Don't Repeat Yourself) principle.
- Enum-based operation handling.
- Code reusability and centralized validation.
- Refactoring without changing existing behavior.

**Issues Faced:**
- Ensuring all previous UC12 tests continued to pass after refactoring.

## UC14 – Temperature Measurement

- Added Celsius, Fahrenheit, and Kelvin units with conversions through Celsius.
- Added default arithmetic capability methods to `IMeasurable`, so existing units retain their arithmetic support.
- Temperature measurements support equality and conversion, but reject addition, subtraction, and division of absolute values.
- Added tests for conversion accuracy, equivalent values, cross-category equality, and unsupported operations.

**Completed:** UC1 – UC14

## Build and test

This project requires JDK 25 and Maven. Compile and run the test suite with:

```shell
mvn clean test
```
