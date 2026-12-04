package com.quantitymeasurement.repository.jpa;

import com.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.quantitymeasurement.repository.QuantityMeasurementRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adapts the domain persistence port to the Spring Data JPA repository.
 */
@Repository
public class JpaQuantityMeasurementRepositoryAdapter
        implements QuantityMeasurementRepository {

    private final QuantityMeasurementJpaRepository repository;

    public JpaQuantityMeasurementRepositoryAdapter(
            QuantityMeasurementJpaRepository repository) {
        this.repository = repository;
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
        return repository.save(measurement);
    }

    @Override
    public Optional<QuantityMeasurementEntity> findById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Id must be positive");
        }
        return repository.findById(id);
    }

    @Override
    public List<QuantityMeasurementEntity> findAll() {
        return repository.findAllByOrderByIdAsc();
    }
}
