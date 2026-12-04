package com.quantitymeasurement.repository;

import com.quantitymeasurement.entity.QuantityMeasurementEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuantityMeasurementRepositoryFactoryTest {

    @Test
    void shouldCreateInMemoryRepositoryWithoutDatabaseConfiguration() {
        try (QuantityMeasurementRepository repository =
                     QuantityMeasurementRepositoryFactory.create(
                             "memory", null, null, null)) {
            assertInstanceOf(
                    InMemoryQuantityMeasurementRepository.class, repository);
            assertEquals(1, repository.save(
                    QuantityMeasurementEntity.pending(
                            "ADD", 1.0, "FEET")).id());
        }
    }

    @Test
    void shouldCreateJdbcRepositoryFromExplicitConfiguration() {
        String jdbcUrl = "jdbc:h2:mem:factory_" + System.nanoTime()
                + ";MODE=MySQL;DB_CLOSE_DELAY=-1";

        try (QuantityMeasurementRepository repository =
                     QuantityMeasurementRepositoryFactory.create(
                             "jdbc", jdbcUrl, "sa", "test")) {
            assertInstanceOf(JdbcQuantityMeasurementRepository.class, repository);
            assertEquals(1, repository.save(
                    QuantityMeasurementEntity.pending(
                            "CONVERT", 12.0, "INCHES")).id());
        }
    }

    @Test
    void shouldRejectUnsupportedTypesAndIncompleteJdbcConfiguration() {
        assertThrows(IllegalArgumentException.class,
                () -> QuantityMeasurementRepositoryFactory.create(
                        "file", null, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> QuantityMeasurementRepositoryFactory.create(
                        "jdbc", "jdbc:mysql://localhost:3306/quantity_measurement",
                        "user", null));
    }
}
