# Quantity Measurement Application

## Introduction

Measurements are often expressed in different units, even when they describe
the same quantity. Comparing 2 feet with 24 inches, adding weights recorded in
grams and pounds, or converting a temperature between Celsius and Fahrenheit
requires consistent conversion rules. Handling those rules separately in
every application can lead to duplicated code and incorrect results.

This project provides a reusable Java measurement engine for comparing and
converting length, weight, volume, and temperature values, and for performing
supported arithmetic on compatible quantities. It demonstrates how to model
units and quantities with shared, testable domain logic, and exposes that
logic through a Spring Boot REST API so other applications can submit
measurements and receive consistent results. The project is also an
incremental learning exercise in object-oriented design, generics, unit
testing, layered architecture, and persistence.

## Contents

- [Features](#features)
- [Supported Measurements](#supported-measurements)
- [Project Structure](#project-structure)
- [Use Cases](#use-cases)
- [REST API](#rest-api)
- [Requirements](#requirements)
- [Build and Test](#build-and-test)
- [Run the Application](#run-the-application)
- [Development Workflow](#development-workflow)

## Features

- Compare measurements across compatible units.
- Convert length, weight, volume, and temperature values.
- Add and subtract compatible quantities.
- Divide compatible quantities to produce dimensionless ratios.
- Reject arithmetic on incompatible units or unsupported temperatures.
- Store successful REST operations in a persistent operation history.
- Expose REST endpoints as JSON or XML.
- Provide OpenAPI documentation and Actuator health information.

## Supported Measurements

| Category | Supported units |
|---|---|
| Length | Feet, Inches, Yards, Centimeters |
| Weight | Kilograms, Grams, Pounds |
| Volume | Litres, Millilitres, Gallons |
| Temperature | Celsius, Fahrenheit, Kelvin |

## Project Structure

```text
src/
|-- main/
|   |-- java/com/quantitymeasurement/
|   |   |-- controller/       REST controllers and API error handling
|   |   |-- dto/              REST request and response objects
|   |   |-- entity/           JPA operation-history entity
|   |   |-- mapping/          Domain, DTO, and unit mapping
|   |   |-- model/            Service-layer quantity model
|   |   |-- repository/       Repository ports and JPA implementation
|   |   |-- service/          Application and arithmetic operations
|   |   |-- Quantity*.java    Measurement units and quantity domain classes
|   |   `-- QuantityMeasurementApp.java
|   `-- resources/
|       |-- application.properties
|       `-- schema.sql
`-- test/
    |-- java/com/quantitymeasurement/
    `-- resources/application-test.properties
```

## Use Cases

| UC | Feature | Short description |
|---|---|---|
| UC1 | Feet equality | Compares two measurements expressed in feet. |
| UC2 | Inches and feet comparison | Adds inch support and compares feet and inch values. |
| UC3 | Generic length quantities | Introduces `QuantityLength` and `LengthUnit`. |
| UC4 | Additional length units | Adds yards and centimeters with conversion support. |
| UC5 | Unit conversion | Converts measurements by instances or raw values and units. |
| UC6 | Quantity addition | Adds measurements after converting them to a common base unit. |
| UC7 | Addition target unit | Returns addition results in a caller-selected unit. |
| UC8 | Conversion refactoring | Moves conversion responsibility into unit implementations. |
| UC9 | Weight measurement | Adds kilograms, grams, pounds, comparison, and conversion. |
| UC10 | Generic quantity class | Adds `IMeasurable` and `Quantity<U>` for category-neutral quantities. |
| UC11 | Volume measurement | Adds litres, millilitres, gallons, comparison, and conversion. |
| UC12 | Subtraction and division | Adds subtraction, target-unit results, division, and validation. |
| UC13 | Centralized arithmetic | Centralizes arithmetic operations and operand validation. |
| UC14 | Temperature measurement | Adds Celsius, Fahrenheit, Kelvin and temperature conversion/comparison. |
| UC15 | N-tier architecture | Separates controller, service, repository, mapper, model, and DTO layers. |
| UC16 | JDBC persistence | Persists operation history using a JDBC repository implementation. |
| UC17 | Spring Framework integration | Adds Spring Boot REST APIs, JPA persistence, validation, Swagger, and Actuator. |

## REST API

The UC17 REST API is available under `/api/measurements` and accepts JSON or XML:

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/measurements/compare` | Compare two measurements |
| `POST` | `/api/measurements/convert` | Convert a measurement to another unit |
| `POST` | `/api/measurements/add` | Add compatible measurements |
| `POST` | `/api/measurements/subtract` | Subtract compatible measurements |
| `POST` | `/api/measurements/divide` | Divide compatible measurements |
| `GET` | `/api/measurements/history` | Retrieve persisted operation history |

Example conversion request:

```json
{
  "measurement": {
    "value": 1.0,
    "unitName": "FEET"
  },
  "targetUnitName": "INCHES"
}
```

Example response:

```json
{
  "value": 12.0,
  "unitName": "INCHES"
}
```

## Requirements

- Java 25 (LTS)
- Maven 3.9 or newer
- MySQL 8 or newer for persistent local execution
- Git and GitHub
- JUnit 5

The test suite uses H2 in-memory databases and does not require MySQL.

## Build and Test

```powershell
mvn clean test
```

This compiles the application and runs the complete JUnit test suite.

## Run the Application

Set MySQL credentials in the current PowerShell session:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:mysql://localhost:3306/quantity_measurement"
$env:SPRING_DATASOURCE_USERNAME = "quantity_app"
$env:SPRING_DATASOURCE_PASSWORD = "your-local-password"
```

Create the MySQL schema before starting:

```sql
CREATE DATABASE IF NOT EXISTS quantity_measurement;
```

Start the Spring Boot application:

```powershell
mvn spring-boot:run
```

| Resource | URL |
|---|---|
| Swagger UI | `http://localhost:8080/swagger-ui/index.html` |
| OpenAPI JSON | `http://localhost:8080/api-docs` |
| Health endpoint | `http://localhost:8080/actuator/health` |

## Development Workflow

The project uses separate feature branches for each use case:

- `main` contains the project overview and release documentation.
- `develop` contains the integrated application code.
- `feature/UCX-*` branches contain individual use-case implementations.

Repository:

<https://github.com/Dheeraj-999/QuantityMeasurementApp>
