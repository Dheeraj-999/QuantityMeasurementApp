# UC17: Spring Framework Integration

UC17 turns the Quantity Measurement application into a Spring Boot REST
service. It preserves the existing unit conversion and comparison rules, and
adds Spring-managed controllers and services, JPA persistence, JSON/XML
request and response support, API documentation, and health monitoring.

## Architecture

- **Application:** `QuantityMeasurementApp` starts the Spring Boot application.
- **Controller:** `QuantityMeasurementController` validates REST requests and
  delegates quantity operations.
- **Service:** `QuantityMeasurementServiceImpl` applies domain rules and
  stores successful operation results within Spring transactions.
- **Persistence:** `QuantityMeasurementJpaRepository` is the Spring Data JPA
  repository. Its adapter implements the application's repository port.
- **Entity and DTOs:** `QuantityMeasurementEntity` maps operation history to
  the relational schema; request and response DTOs define the REST contract.
- **Error handling:** `ApiExceptionHandler` returns consistent client and
  persistence error responses.

Successful conversions, additions, subtractions, and divisions are recorded
in `quantity_measurement_history`. Comparisons do not create history entries.
The repository interface keeps the service independent of JPA; the former
UC16 JDBC implementation is replaced by Spring Data JPA in this branch.

## Requirements

- Java 25 (LTS)
- Maven 3.9+
- MySQL 8+ for running with persistent local data

The automated tests use an isolated in-memory H2 database. MySQL Workbench is
optional and is not needed to build or test the project.

## MySQL setup

Create the schema in MySQL Workbench or a MySQL client:

```sql
CREATE DATABASE IF NOT EXISTS quantity_measurement;
```

For local development, use a dedicated database account instead of sharing
the MySQL root password with the application. For example, replace the
placeholder locally and grant only the needed permissions:

```sql
CREATE USER 'quantity_app'@'localhost' IDENTIFIED BY 'use-a-local-password';
GRANT SELECT, INSERT, CREATE ON quantity_measurement.* TO 'quantity_app'@'localhost';
```

The application creates `quantity_measurement_history` if it is missing, then
validates that the table matches the JPA entity. The default JDBC URL is
`jdbc:mysql://localhost:3306/quantity_measurement`. The supplied URL
`jdbc:mysql://localhost:3306/?user=root` does not select a database; use the
schema-specific URL instead.

Set connection details in the current PowerShell session before running the
application. Do not put database passwords in source files or commit them:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:mysql://localhost:3306/quantity_measurement"
$env:SPRING_DATASOURCE_USERNAME = "quantity_app"
$env:SPRING_DATASOURCE_PASSWORD = "your-local-password"
```

The URL defaults to the schema above and the username defaults to `root`.
`SPRING_DATASOURCE_PASSWORD` must be set when running against MySQL.

## Build, test, and run

```powershell
mvn clean test
mvn spring-boot:run
```

The tests activate the `test` profile and use H2, so they do not connect to or
modify your MySQL database.

## REST API

Base path: `/api/measurements`. POST endpoints accept and return either
`application/json` or `application/xml`.

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/measurements/compare` | Compare two measurements |
| POST | `/api/measurements/convert` | Convert one measurement to a target unit |
| POST | `/api/measurements/add` | Add two compatible measurements |
| POST | `/api/measurements/subtract` | Subtract two compatible measurements |
| POST | `/api/measurements/divide` | Divide two compatible measurements |
| GET | `/api/measurements/history` | Retrieve persisted operation history |

Conversion request:

```json
{
  "measurement": { "value": 1.0, "unitName": "FEET" },
  "targetUnitName": "INCHES"
}
```

The conversion response is:

```json
{ "value": 12.0, "unitName": "INCHES" }
```

Comparison and division requests use `first` and `second` measurement fields.
Addition and subtraction use those same fields and accept an optional
`targetUnitName`; if omitted, the result uses the first measurement's unit.
Expected input or arithmetic errors return HTTP 400, unsupported domain
operations return HTTP 422, and database failures return HTTP 500 without
exposing internal database details.

## API documentation and health

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`
- Health: `http://localhost:8080/actuator/health`

Only the Actuator `health` and `info` endpoints are exposed. Spring Security
authentication is not enabled in this use case.
