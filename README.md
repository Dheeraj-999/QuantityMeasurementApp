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
