## UC14 – Temperature Measurement

- Added Celsius, Fahrenheit, and Kelvin units with conversions through Celsius.
- Added default arithmetic capability methods to `IMeasurable`, so existing units retain their arithmetic support.
- Temperature measurements support equality and conversion, but reject addition, subtraction, and division of absolute values.
- Added tests for conversion accuracy, equivalent values, cross-category equality, and unsupported operations.

## UC15 – N-Tier Architecture

The application entry point now wires the controller, service, mapper, and repository. The controller accepts DTOs; the service delegates measurement operations to the existing quantity domain and records successful conversion and arithmetic results through a repository interface.

- `controller`: request handling and delegation
- `service`: comparison, conversion, arithmetic, and measurement-history logic
- `model`, `dto`, `entity`: internal quantities and boundary/persistence records
- `repository`: repository contract and thread-safe in-memory implementation
- `mapping`: unit-name and DTO/model conversion

The in-memory repository is replaceable; this feature does not add a database or external framework. Validation errors from the measurement domain are surfaced to callers.

Focused UC15 tests cover mapping, controller delegation, service operations and history, and repository behavior.

**Completed:** UC1 – UC15

## Build and test

This project requires JDK 25 and Maven. Compile and run the test suite with:

```shell
mvn clean test
```
