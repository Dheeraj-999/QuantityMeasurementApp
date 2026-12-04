package com.quantitymeasurement.repository;

import com.quantitymeasurement.entity.QuantityMeasurementEntity;

import java.util.List;
import java.util.Optional;

public interface QuantityMeasurementRepository {

    QuantityMeasurementEntity save(QuantityMeasurementEntity measurement);

    Optional<QuantityMeasurementEntity> findById(long id);

    List<QuantityMeasurementEntity> findAll();
}
