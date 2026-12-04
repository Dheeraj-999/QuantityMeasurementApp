package com.quantitymeasurement.repository;

import com.quantitymeasurement.entity.QuantityMeasurementEntity;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe, process-local repository for tests and non-persistent runs.
 */
public class InMemoryQuantityMeasurementRepository
        implements QuantityMeasurementRepository {

    private final AtomicLong nextId = new AtomicLong();
    private final ConcurrentSkipListMap<Long, QuantityMeasurementEntity> measurements =
            new ConcurrentSkipListMap<>();

    @Override
    public QuantityMeasurementEntity save(QuantityMeasurementEntity measurement) {
        if (measurement == null) {
            throw new IllegalArgumentException("Measurement cannot be null");
        }
        if (measurement.id() != 0) {
            throw new IllegalArgumentException(
                    "Only unsaved measurements can be inserted");
        }

        long id = nextId.incrementAndGet();
        QuantityMeasurementEntity saved = new QuantityMeasurementEntity(
                id,
                measurement.operation(),
                measurement.value(),
                measurement.unitName(),
                Instant.now());
        measurements.put(id, saved);
        return saved;
    }

    @Override
    public Optional<QuantityMeasurementEntity> findById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Id must be positive");
        }
        return Optional.ofNullable(measurements.get(id));
    }

    @Override
    public List<QuantityMeasurementEntity> findAll() {
        return List.copyOf(measurements.values());
    }
}
