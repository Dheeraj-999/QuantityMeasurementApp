package com.quantitymeasurement.repository;

import com.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.quantitymeasurement.exception.QuantityMeasurementPersistenceException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcQuantityMeasurementRepositoryTest {

    private String jdbcUrl;
    private JdbcQuantityMeasurementRepository repository;

    @BeforeEach
    void setUp() {
        jdbcUrl = "jdbc:h2:mem:uc16_" + UUID.randomUUID().toString().replace("-", "")
                + ";MODE=MySQL;DB_CLOSE_DELAY=-1";
        repository = new JdbcQuantityMeasurementRepository(createPool(jdbcUrl));
    }

    @AfterEach
    void tearDown() {
        repository.close();
    }

    @Test
    void shouldCreateSchemaAndPersistMeasurementHistory() {
        assertTrue(repository.findAll().isEmpty());

        QuantityMeasurementEntity saved = repository.save(
                QuantityMeasurementEntity.pending("ADD", 2.0, "FEET"));

        assertTrue(saved.id() > 0);
        assertNotNull(saved.createdAt());
        assertEquals(saved, repository.findById(saved.id()).orElseThrow());
        assertEquals(1, repository.findAll().size());

        try (JdbcQuantityMeasurementRepository secondRepository =
                     new JdbcQuantityMeasurementRepository(createPool(jdbcUrl))) {
            assertEquals(saved, secondRepository.findById(saved.id()).orElseThrow());
        }
    }

    @Test
    void shouldUsePreparedStatementsForStoredValues() {
        String operation = "ADD' OR '1'='1";
        QuantityMeasurementEntity saved = repository.save(
                QuantityMeasurementEntity.pending(operation, 3.0, "FEET"));

        assertEquals(operation,
                repository.findById(saved.id()).orElseThrow().operation());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void shouldRollbackFailedWritesAndKeepRepositoryUsable() {
        assertThrows(QuantityMeasurementPersistenceException.class,
                () -> repository.save(QuantityMeasurementEntity.pending(
                        "A".repeat(33), 1.0, "FEET")));
        assertTrue(repository.findAll().isEmpty());

        repository.save(
                QuantityMeasurementEntity.pending("ADD", 1.0, "FEET"));
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void shouldRejectInvalidMeasurementsAndIds() {
        assertThrows(IllegalArgumentException.class,
                () -> repository.save(null));
        assertThrows(IllegalArgumentException.class,
                () -> repository.findById(0));
    }

    private static HikariDataSource createPool(String jdbcUrl) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setUsername("sa");
        config.setPassword("test");
        config.setMaximumPoolSize(2);
        return new HikariDataSource(config);
    }
}
