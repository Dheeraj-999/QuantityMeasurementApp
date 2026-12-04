package com.quantitymeasurement.repository;

import com.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.quantitymeasurement.exception.QuantityMeasurementPersistenceException;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC repository using a HikariCP pool and creating its table at startup.
 */
public class JdbcQuantityMeasurementRepository
        implements QuantityMeasurementRepository {

    private static final String CREATE_TABLE_SQL =
            "CREATE TABLE IF NOT EXISTS quantity_measurement_history ("
                    + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, "
                    + "operation VARCHAR(32) NOT NULL, "
                    + "measurement_value DOUBLE PRECISION NOT NULL, "
                    + "unit_name VARCHAR(64) NOT NULL, "
                    + "created_at TIMESTAMP NOT NULL)";

    private static final String INSERT_SQL =
            "INSERT INTO quantity_measurement_history "
                    + "(operation, measurement_value, unit_name, created_at) "
                    + "VALUES (?, ?, ?, ?)";

    private static final String SELECT_COLUMNS =
            "SELECT id, operation, measurement_value, unit_name, created_at "
                    + "FROM quantity_measurement_history ";

    private final HikariDataSource dataSource;

    public JdbcQuantityMeasurementRepository(HikariDataSource dataSource) {
        if (dataSource == null) {
            throw new IllegalArgumentException("Data source cannot be null");
        }
        this.dataSource = dataSource;
        try {
            initializeSchema();
        } catch (QuantityMeasurementPersistenceException exception) {
            dataSource.close();
            throw exception;
        }
    }

    @Override
    public QuantityMeasurementEntity save(
            QuantityMeasurementEntity measurement) {
        if (measurement == null) {
            throw new IllegalArgumentException("Measurement cannot be null");
        }
        if (measurement.id() != 0) {
            throw new IllegalArgumentException(
                    "Only unsaved measurements can be inserted");
        }

        Instant createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(
                    INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, measurement.operation());
                statement.setDouble(2, measurement.value());
                statement.setString(3, measurement.unitName());
                statement.setTimestamp(4, Timestamp.from(createdAt));

                if (statement.executeUpdate() != 1) {
                    throw new SQLException(
                            "Insert did not create exactly one measurement");
                }

                long id;
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException(
                                "Database did not return a measurement id");
                    }
                    id = keys.getLong(1);
                }

                connection.commit();
                return new QuantityMeasurementEntity(
                        id,
                        measurement.operation(),
                        measurement.value(),
                        measurement.unitName(),
                        createdAt);
            } catch (SQLException exception) {
                rollback(connection, exception);
                throw exception;
            }
        } catch (SQLException exception) {
            throw new QuantityMeasurementPersistenceException(
                    "Unable to save measurement", exception);
        }
    }

    @Override
    public Optional<QuantityMeasurementEntity> findById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Id must be positive");
        }

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT_COLUMNS + "WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        ? Optional.of(toEntity(resultSet))
                        : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new QuantityMeasurementPersistenceException(
                    "Unable to find measurement by id", exception);
        }
    }

    @Override
    public List<QuantityMeasurementEntity> findAll() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT_COLUMNS + "ORDER BY id");
             ResultSet resultSet = statement.executeQuery()) {
            List<QuantityMeasurementEntity> measurements = new ArrayList<>();
            while (resultSet.next()) {
                measurements.add(toEntity(resultSet));
            }
            return List.copyOf(measurements);
        } catch (SQLException exception) {
            throw new QuantityMeasurementPersistenceException(
                    "Unable to retrieve measurement history", exception);
        }
    }

    @Override
    public void close() {
        dataSource.close();
    }

    private void initializeSchema() {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE_SQL);
        } catch (SQLException exception) {
            throw new QuantityMeasurementPersistenceException(
                    "Unable to initialize quantity measurement schema",
                    exception);
        }
    }

    private static QuantityMeasurementEntity toEntity(ResultSet resultSet)
            throws SQLException {
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        return new QuantityMeasurementEntity(
                resultSet.getLong("id"),
                resultSet.getString("operation"),
                resultSet.getDouble("measurement_value"),
                resultSet.getString("unit_name"),
                createdAt.toInstant());
    }

    private static void rollback(
            Connection connection, SQLException originalException) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            originalException.addSuppressed(rollbackException);
        }
    }
}
