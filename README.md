# Quantity Measurement Application

## Introduction

Measurements are often expressed in different units, even when they describe
the same quantity. Comparing 2 feet with 24 inches, adding weights recorded in
grams and pounds, or converting a temperature between Celsius and Fahrenheit
requires consistent conversion rules. If each feature implements its own
conversion logic, the code is duplicated, difficult to test, and prone to
rounding and unit-mismatch errors.

This project provides a reusable Java measurement engine for comparing and
converting length, weight, volume, and temperature values, and for performing
supported arithmetic on compatible quantities. It demonstrates how to model
units and quantities with shared, testable domain logic, and exposes that
logic through a Spring Boot REST API so other applications can submit
measurements and receive consistent results. The project is also an
incremental learning exercise in object-oriented design, generics, unit
testing, layered architecture, and persistence.

The service can be used as a small backend component in systems that accept
measurements from different sources—for example, an inventory tool receiving
package dimensions in inches and centimeters, or an application comparing
quantities entered in different units. It is an educational project, not a
complete physical-units or scientific-computing platform.

## Contents

- [Why this project](#why-this-project)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Supported Measurements](#supported-measurements)
- [Measurement and Arithmetic Rules](#measurement-and-arithmetic-rules)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Use Cases](#use-cases)
- [REST API](#rest-api)
- [Persistence and Database Setup](#persistence-and-database-setup)
- [Requirements](#requirements)
- [Get the Source Code](#get-the-source-code)
- [Build and Test](#build-and-test)
- [Run the Application](#run-the-application)
- [Errors and Validation](#errors-and-validation)
- [Tests](#tests)
- [Troubleshooting](#troubleshooting)
- [Development Workflow](#development-workflow)

## Why this project

The project addresses a common software problem: values cannot safely be
compared or combined until their units and measurement categories are
understood. It provides one place to define conversion rules and reuse them
across comparison, conversion, and arithmetic operations.

The implementation focuses on:

- **Correctness:** convert compatible values through a category-specific
  base unit before comparing or calculating.
- **Reuse:** the generic `Quantity<U>` type shares behavior across supported
  measurement categories instead of duplicating it for each one.
- **Clear boundaries:** HTTP handling, domain rules, mapping, and persistence
  are separated into layers.
- **Verifiability:** automated tests cover conversions, comparisons,
  arithmetic, REST behavior, validation, and persistence.
- **Integration:** the REST API accepts requests from clients written in any
  language that can send HTTP and JSON or XML.

It is intended for learning and demonstration, and as a starting point for
small measurement-focused integrations. It does not currently implement
authentication, localization, user-specific history, or every unit system.

## Features

- Compare values expressed in different units within the same measurement
  category.
- Convert length, weight, volume, and temperature values.
- Add and subtract compatible quantities, optionally selecting the result
  unit.
- Divide compatible quantities to produce a dimensionless ratio.
- Reject unsupported units, non-finite numeric values, incompatible
  categories, and arithmetic on absolute temperatures.
- Store successful conversions and arithmetic results in an operation
  history; comparisons are not persisted.
- Accept and return REST payloads as JSON or XML.
- Document the API with OpenAPI/Swagger UI and expose health information with
  Spring Boot Actuator.
- Use an in-memory H2 database for tests and MySQL for the documented local
  runtime setup.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Language and runtime |
| Maven | Build, dependency management, and test execution |
| Spring Boot 4.2 | Application bootstrap and dependency injection |
| Spring Web MVC | REST endpoints and HTTP message conversion |
| Jakarta Bean Validation | Request validation |
| Spring Data JPA and Hibernate | ORM and relational persistence |
| MySQL 8+ | Persistent local runtime database |
| H2 | Isolated in-memory test database |
| Jackson XML | XML request and response support |
| Springdoc OpenAPI | OpenAPI description and Swagger UI |
| Spring Boot Actuator | Health and info endpoints |
| JUnit 5 and Spring Boot Test | Automated unit and REST testing |

## Supported Measurements

| Category | Supported unit names | Internal base unit |
|---|---|---|
| Length | `FEET`, `INCHES`, `YARDS`, `CENTIMETERS` | Feet |
| Weight | `KILOGRAM`, `GRAM`, `POUND` | Kilogram |
| Volume | `LITRE`, `MILLILITRE`, `GALLON` | Litre |
| Temperature | `CELSIUS`, `FAHRENHEIT`, `KELVIN` | Celsius |

Unit names in API requests are case-insensitive; the API response uses the
canonical uppercase unit name. The set of supported names is explicit: for
example, the API expects `KILOGRAM`, `LITRE`, and `GALLON` (singular).

## Measurement and Arithmetic Rules

- **Category compatibility:** operations work across units in the same
  category (for example, feet and inches). A length cannot be added to a
  weight, and a unit from another category cannot be selected as the result.
- **Conversions:** length, weight, and volume units convert to and from their
  base units using category-specific factors. Temperature uses offset-aware
  formulas rather than a simple multiplier.
- **Comparisons:** quantities are compared by their equivalent base values,
  so values in different units can compare as equal.
- **Arithmetic:** addition, subtraction, and division operate on compatible
  measurements. Addition and subtraction return the first operand's unit by
  default; requests may specify another compatible `targetUnitName`.
- **Temperature:** Celsius, Fahrenheit, and Kelvin can be converted and
  compared. Arithmetic on absolute temperatures is rejected because adding,
  subtracting, or dividing absolute temperature values is not meaningful in
  this model.
- **Input values:** values must be finite numbers. Division by zero and
  results outside the supported numeric range are rejected.
- **History:** successful conversions, additions, subtractions, and divisions
  are recorded. Comparisons and unsuccessful operations do not create history
  entries.

## Architecture

The UC17 Spring Boot application uses a layered design:

1. **Controller layer** receives and validates HTTP requests and maps domain
   errors to HTTP responses.
2. **DTO and mapper layer** defines the external request/response contract and
   resolves unit names to domain units.
3. **Service layer** coordinates operations, applies domain behavior, and
   records successful results.
4. **Domain layer** (`Quantity`, `IMeasurable`, and unit enums) owns conversion,
   equality, and arithmetic rules independently of HTTP and database details.
5. **Repository layer** provides a persistence port and a Spring Data JPA
   adapter.
6. **Database layer** stores operation history in
   `quantity_measurement_history`.

The repository interface keeps the service decoupled from JPA, while tests
use an isolated H2 database rather than a developer's MySQL instance.

## Project Structure

```text
src/
|-- main/
|   |-- java/com/quantitymeasurement/
|   |   |-- controller/       REST endpoints and centralized API errors
|   |   |-- dto/              HTTP request and response records
|   |   |-- entity/           JPA operation-history entity
|   |   |-- mapping/          DTO, model, and unit-name mapping
|   |   |-- model/            Service-layer quantity model
|   |   |-- repository/       Repository port and JPA adapter
|   |   |-- service/          Use-case orchestration and persistence
|   |   |-- *Unit.java        Length, weight, volume, and temperature units
|   |   |-- Quantity.java     Generic quantity and arithmetic behavior
|   |   `-- QuantityMeasurementApp.java  Spring Boot entry point
|   `-- resources/
|       |-- application.properties       Runtime Spring configuration
|       `-- schema.sql                   Operation-history table
`-- test/
    |-- java/com/quantitymeasurement/    Unit, service, and API tests
    `-- resources/application-test.properties
```

## Use Cases

| UC | Feature | What it introduced |
|---|---|---|
| UC1 | Feet equality | Established the first measurement value object and equality behavior for feet. |
| UC2 | Inches and feet comparison | Added inches and enabled equivalent feet/inch comparisons. |
| UC3 | Generic length quantities | Introduced `QuantityLength` and `LengthUnit` to organize length values and units. |
| UC4 | Additional length units | Added yards and centimeters and conversions among length units. |
| UC5 | Unit conversion | Added reusable conversion operations for measurements and raw values. |
| UC6 | Quantity addition | Added addition by converting operands to a common base unit first. |
| UC7 | Addition target unit | Allowed an addition result to be expressed in a selected compatible unit. |
| UC8 | Conversion refactoring | Moved conversion responsibility to unit implementations to simplify quantity logic. |
| UC9 | Weight measurement | Added kilograms, grams, and pounds with conversion and comparison. |
| UC10 | Generic quantity class | Introduced `IMeasurable` and `Quantity<U>` to share behavior across categories. |
| UC11 | Volume measurement | Added litres, millilitres, and gallons to the generic quantity model. |
| UC12 | Subtraction and division | Added subtraction, target-unit results, division, and divide-by-zero validation. |
| UC13 | Centralized arithmetic | Unified operand validation and arithmetic implementation to reduce duplication. |
| UC14 | Temperature measurement | Added Celsius, Fahrenheit, and Kelvin conversion/comparison with arithmetic restrictions. |
| UC15 | N-tier architecture | Separated controller, service, repository, mapper, model, and DTO responsibilities. |
| UC16 | JDBC persistence | Added a JDBC-backed operation-history persistence implementation. |
| UC17 | Spring Framework integration | Replaced the JDBC implementation with Spring-managed REST, validation, and JPA components. |

## REST API

The UC17 REST API is available under `/api/measurements`. POST endpoints
accept JSON or XML request bodies and can return JSON or XML. Use the same
format in the `Content-Type` and `Accept` headers.

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/measurements/compare` | Compare two compatible measurements |
| `POST` | `/api/measurements/convert` | Convert a measurement to another unit in its category |
| `POST` | `/api/measurements/add` | Add two compatible measurements |
| `POST` | `/api/measurements/subtract` | Subtract the second measurement from the first |
| `POST` | `/api/measurements/divide` | Divide the first measurement by the second |
| `GET` | `/api/measurements/history` | Retrieve saved successful operation results |

All unit names correspond to the supported names in the table above. A
measurement object has a numeric `value` and a string `unitName`.

### Convert

Request:

```json
{
  "measurement": {
    "value": 1.0,
    "unitName": "FEET"
  },
  "targetUnitName": "INCHES"
}
```

Response:

```json
{
  "value": 12.0,
  "unitName": "INCHES"
}
```

### Compare

Request:

```json
{
  "first": { "value": 2, "unitName": "FEET" },
  "second": { "value": 24, "unitName": "INCHES" }
}
```

Response:

```json
{ "equal": true }
```

### Add and subtract

Both operations accept `first`, `second`, and an optional `targetUnitName`.
When omitted, the result is expressed in the first measurement's unit.

Request:

```json
{
  "first": { "value": 1, "unitName": "FEET" },
  "second": { "value": 12, "unitName": "INCHES" },
  "targetUnitName": "INCHES"
}
```

For `/add`, the response is:

```json
{ "value": 24.0, "unitName": "INCHES" }
```

For `/subtract` with the same request, the response is:

```json
{ "value": 0.0, "unitName": "INCHES" }
```

### Divide

Request:

```json
{
  "first": { "value": 6, "unitName": "KILOGRAM" },
  "second": { "value": 3, "unitName": "KILOGRAM" }
}
```

Response:

```json
{ "ratio": 2.0 }
```

### Read operation history

`GET /api/measurements/history` returns a JSON array, ordered by the saved
record IDs:

```json
[
  {
    "id": 1,
    "operation": "CONVERT",
    "value": 12.0,
    "unitName": "INCHES",
    "createdAt": "2026-12-04T10:00:00Z"
  }
]
```

The timestamp shown is an example; actual values are generated when the
operation is persisted.

### Try a request from PowerShell

With the application running locally, call the conversion endpoint:

```powershell
$body = @{
    measurement = @{ value = 1.0; unitName = "FEET" }
    targetUnitName = "INCHES"
} | ConvertTo-Json

Invoke-RestMethod `
    -Uri "http://localhost:8080/api/measurements/convert" `
    -Method Post `
    -ContentType "application/json" `
    -Headers @{ Accept = "application/json" } `
    -Body $body
```

## Persistence and Database Setup

UC17 uses Spring Data JPA to store operation history in the
`quantity_measurement_history` table. At startup, the SQL initialization
script creates the table if it does not exist, and Hibernate validates that
the table matches the entity mapping. The application does not configure
Hibernate to automatically alter an existing table.

Create the database in MySQL:

```sql
CREATE DATABASE IF NOT EXISTS quantity_measurement;
```

For local development, create a dedicated account rather than using the MySQL
root account:

```sql
CREATE USER 'quantity_app'@'localhost' IDENTIFIED BY 'replace-with-a-local-password';
GRANT SELECT, INSERT, CREATE ON quantity_measurement.* TO 'quantity_app'@'localhost';
```

Keep the real password outside the repository. Set the datasource variables
in the shell before starting the application, as described in
[Run the Application](#run-the-application). The default URL is
`jdbc:mysql://localhost:3306/quantity_measurement`; set a URL that includes
the database name rather than connecting only to the MySQL server.

The test profile uses an in-memory H2 database. Tests do not connect to, read,
or modify the MySQL database.

## Requirements

- Java 25 (LTS)
- Maven 3.9 or newer
- MySQL 8 or newer for persistent local execution
- Git for obtaining the source

MySQL is not required to compile or run the tests.

## Get the Source Code

The UC17 application is currently developed on the
`feature/UC17-Spring-Framework-Integration` branch. Clone the repository and
check out that branch to build and run the REST application:

```powershell
git clone https://github.com/Dheeraj-999/QuantityMeasurementApp.git
Set-Location QuantityMeasurementApp
git switch --track origin/feature/UC17-Spring-Framework-Integration
```

## Build and Test

```powershell
mvn clean test
```

This compiles the application and runs the complete JUnit test suite. Tests
use the `test` profile and H2, so a running MySQL server is not required.

## Run the Application

1. Create the database and application account using the SQL in
   [Persistence and Database Setup](#persistence-and-database-setup).
2. Set the datasource configuration in the current PowerShell session:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:mysql://localhost:3306/quantity_measurement"
$env:SPRING_DATASOURCE_USERNAME = "quantity_app"
$env:SPRING_DATASOURCE_PASSWORD = "your-local-password"
```

3. Start Spring Boot:

```powershell
mvn spring-boot:run
```

4. Confirm the application is healthy and open the API documentation:

| Resource | URL |
|---|---|
| Swagger UI | `http://localhost:8080/swagger-ui/index.html` |
| OpenAPI JSON | `http://localhost:8080/api-docs` |
| Health endpoint | `http://localhost:8080/actuator/health` |

Only the Actuator `health` and `info` endpoints are exposed. Authentication is
not enabled in this use case; do not expose this development configuration to
an untrusted network without adding appropriate security controls.

## Errors and Validation

The API uses a consistent JSON/XML error object with `status`, `error`, and
`message` fields. The main status codes are:

| HTTP status | Meaning |
|---|---|
| `400 Bad Request` | Malformed request, missing required values, unsupported unit, incompatible category, non-finite value, or arithmetic error such as division by zero |
| `422 Unprocessable Content` | A domain operation is not supported, such as arithmetic on absolute temperatures |
| `500 Internal Server Error` | A persistence operation failed; the response avoids exposing database internals |

Example client error:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Unsupported unit: FURLONG"
}
```

Request measurements require a finite numeric `value` and a non-blank
`unitName`. Comparison, addition, subtraction, and division require both
`first` and `second` measurements. Conversion also requires a target unit.

## Tests

The test suite includes:

- Unit-level tests for measurements, conversion, equality, arithmetic, and
  arithmetic capability rules.
- Mapper and service tests for API-to-domain translation and operation
  behavior.
- Repository tests for in-memory persistence behavior.
- Spring Boot REST tests using MockMvc and an isolated H2 database, including
  successful requests and invalid inputs.

Run all tests with `mvn clean test`. The H2 test database is configured in
`src/test/resources/application-test.properties`.

## Troubleshooting

### Maven reports that Java release 25 is unsupported

The Maven process is using a JDK older than Java 25. Install JDK 25 and ensure
`JAVA_HOME` and `PATH` point to that JDK before running Maven:

```powershell
$env:JAVA_HOME = "C:\Path\To\jdk-25"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
java -version
mvn -version
```

### The application cannot connect to MySQL

Confirm MySQL is running, the `quantity_measurement` database exists, and the
datasource URL, username, and password are set in the same shell used to run
Maven. Verify the account has the schema permissions shown above.

### A unit is rejected

Check the unit spelling against
[Supported Measurements](#supported-measurements). Unit names are matched
case-insensitively, but only the listed singular names are registered.

## Development Workflow

The project uses feature branches to develop use cases incrementally:

- `main` contains the project overview and repository documentation.
- `develop` is the integration branch for completed use cases.
- `feature/UCX-*` branches isolate individual use-case work. UC17's
  Spring/JPA REST implementation is on
  `feature/UC17-Spring-Framework-Integration`.

Typical contribution steps are:

1. Create or switch to the feature branch for the use case.
2. Implement the functionality and add focused tests.
3. Run `mvn clean test`.
4. Update the relevant documentation.
5. Commit and push the feature branch, then open a pull request for review.

## Repository

<https://github.com/Dheeraj-999/QuantityMeasurementApp>
