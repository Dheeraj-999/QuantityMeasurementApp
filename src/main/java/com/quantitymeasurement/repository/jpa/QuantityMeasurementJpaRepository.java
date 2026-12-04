package com.quantitymeasurement.repository.jpa;

import com.quantitymeasurement.entity.QuantityMeasurementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data creates the concrete persistence implementation at runtime.
 */
public interface QuantityMeasurementJpaRepository
        extends JpaRepository<QuantityMeasurementEntity, Long> {

    List<QuantityMeasurementEntity> findAllByOrderByIdAsc();
}
