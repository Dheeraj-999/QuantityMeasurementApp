package com.quantitymeasurement.repository;

import com.quantitymeasurement.entity.QuantityMeasurementEntity;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InMemoryQuantityMeasurementRepositoryTest {

    private final InMemoryQuantityMeasurementRepository repository =
            new InMemoryQuantityMeasurementRepository();

    @Test
    void shouldAssignIdsAndReturnMeasurementsInInsertionOrder() {
        QuantityMeasurementEntity first = repository.save(
                QuantityMeasurementEntity.pending("CONVERT", 12.0, "INCHES"));
        QuantityMeasurementEntity second = repository.save(
                QuantityMeasurementEntity.pending("ADD", 2.0, "FEET"));

        assertEquals(1L, first.id());
        assertEquals(2L, second.id());
        assertEquals(List.of(first, second), repository.findAll());
        assertEquals(first, repository.findById(first.id()).orElseThrow());
        assertFalse(repository.findById(100L).isPresent());
    }

    @Test
    void shouldRejectInvalidSaveRequests() {
        assertThrows(IllegalArgumentException.class,
                () -> repository.save(null));
        assertThrows(IllegalArgumentException.class,
                () -> repository.save(new QuantityMeasurementEntity(
                        1L, "ADD", 2.0, "FEET")));
        assertThrows(IllegalArgumentException.class,
                () -> repository.findById(0));
    }

    @Test
    void shouldReturnAnImmutableHistorySnapshot() {
        repository.save(
                QuantityMeasurementEntity.pending("ADD", 2.0, "FEET"));
        List<QuantityMeasurementEntity> history = repository.findAll();

        assertThrows(UnsupportedOperationException.class,
                () -> history.clear());
        assertEquals(1, repository.findAll().size());
    }
}
