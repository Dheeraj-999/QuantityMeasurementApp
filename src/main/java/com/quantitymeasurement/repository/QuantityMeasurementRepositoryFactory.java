package com.quantitymeasurement.repository;

import com.quantitymeasurement.exception.QuantityMeasurementPersistenceException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.util.Locale;
import java.util.Map;

/**
 * Selects in-memory or JDBC persistence using explicit configuration.
 */
public final class QuantityMeasurementRepositoryFactory {

    public static final String REPOSITORY_ENV = "QUANTITY_REPOSITORY";
    public static final String URL_ENV = "QUANTITY_DB_URL";
    public static final String USERNAME_ENV = "QUANTITY_DB_USERNAME";
    public static final String PASSWORD_ENV = "QUANTITY_DB_PASSWORD";

    private QuantityMeasurementRepositoryFactory() {
    }

    /**
     * Builds the configured repository; memory storage remains the safe default.
     */
    public static QuantityMeasurementRepository createFromEnvironment() {
        Map<String, String> environment = System.getenv();
        return create(
                environment.getOrDefault(REPOSITORY_ENV, "memory"),
                environment.get(URL_ENV),
                environment.get(USERNAME_ENV),
                environment.get(PASSWORD_ENV));
    }

    /**
     * Creates a repository for dependency injection and isolated tests.
     */
    public static QuantityMeasurementRepository create(
            String repositoryType,
            String jdbcUrl,
            String username,
            String password) {
        if (repositoryType == null || repositoryType.isBlank()) {
            throw new IllegalArgumentException("Repository type cannot be blank");
        }

        return switch (repositoryType.trim().toLowerCase(Locale.ROOT)) {
            case "memory" -> new InMemoryQuantityMeasurementRepository();
            case "jdbc" -> createJdbcRepository(
                    jdbcUrl, username, password);
            default -> throw new IllegalArgumentException(
                    "Unsupported repository type: " + repositoryType);
        };
    }

    private static QuantityMeasurementRepository createJdbcRepository(
            String jdbcUrl, String username, String password) {
        requireConfiguration(URL_ENV, jdbcUrl);
        requireConfiguration(USERNAME_ENV, username);
        requireConfiguration(PASSWORD_ENV, password);

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(username);
        config.setPassword(password);
        config.setMinimumIdle(1);
        config.setMaximumPoolSize(5);
        config.setPoolName("QuantityMeasurementPool");

        try {
            return new JdbcQuantityMeasurementRepository(
                    new HikariDataSource(config));
        } catch (QuantityMeasurementPersistenceException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new QuantityMeasurementPersistenceException(
                    "Unable to create JDBC repository", exception);
        }
    }

    private static void requireConfiguration(String name, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Set " + name + " before selecting JDBC persistence");
        }
    }
}
