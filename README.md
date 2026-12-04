## UC16 – Database Integration with JDBC

UC16 adds persistent measurement history while keeping the UC15 service and controller boundaries. `QuantityMeasurementRepositoryFactory` selects the in-memory implementation or a JDBC implementation backed by MySQL and a HikariCP connection pool. The JDBC repository creates its history table automatically, uses prepared statements for values, and wraps write transactions with commit/rollback handling. Records include an operation, result, unit, and creation timestamp.

The application defaults to in-memory storage. To select JDBC, configure these process environment variables:

```powershell
$env:QUANTITY_REPOSITORY = "jdbc"
$env:QUANTITY_DB_URL = "jdbc:mysql://localhost:3306/quantity_measurement"
$env:QUANTITY_DB_USERNAME = "quantity_app"
$env:QUANTITY_DB_PASSWORD = "your-local-password"
```

Create the database and a dedicated application user once in MySQL Workbench (the application creates its table). Replace the example password with a private value:

```sql
CREATE DATABASE IF NOT EXISTS quantity_measurement;
CREATE USER 'quantity_app'@'localhost' IDENTIFIED BY 'replace-with-a-private-password';
GRANT SELECT, INSERT, CREATE ON quantity_measurement.* TO 'quantity_app'@'localhost';
```

Do not put credentials in source control. The JDBC integration tests use an isolated in-memory H2 database and do not require MySQL.

**Completed:** UC1 – UC16

## Build and test

This project requires JDK 25 and Maven. Compile and run all tests with:

```powershell
mvn clean test
mvn exec:java
```
