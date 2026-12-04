package com.quantitymeasurement.repository;

import com.quantitymeasurement.entity.QuantityMeasurementEntity;

import java.util.List;
import java.util.Optional;

/**
 * Stores measurement history independently of the persistence technology.
 */
public interface QuantityMeasurementRepository extends AutoCloseable {

    QuantityMeasurementEntity save(QuantityMeasurementEntity measurement);

    Optional<QuantityMeasurementEntity> findById(long id);

    List<QuantityMeasurementEntity> findAll();

    @Override
    default void close() {
    }
}
