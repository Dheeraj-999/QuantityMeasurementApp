package com.quantitymeasurement.service;

import com.quantitymeasurement.IMeasurable;
import com.quantitymeasurement.Quantity;
import com.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.quantitymeasurement.model.QuantityModel;
import com.quantitymeasurement.repository.QuantityMeasurementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class QuantityMeasurementServiceImpl implements QuantityMeasurementService {

    private final QuantityMeasurementRepository repository;

    public QuantityMeasurementServiceImpl(
            QuantityMeasurementRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null");
        }
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public <U extends IMeasurable> boolean compare(
            QuantityModel<U> first, QuantityModel<U> second) {
        requireOperands(first, second);
        return first.quantity().equals(second.quantity());
    }

    @Override
    public <U extends IMeasurable> QuantityModel<U> convert(
            QuantityModel<U> measurement, U targetUnit) {
        if (measurement == null) {
            throw new IllegalArgumentException("Measurement cannot be null");
        }
        if (targetUnit == null) {
            throw new IllegalArgumentException("Target unit cannot be null");
        }

        QuantityModel<U> result =
                new QuantityModel<>(measurement.quantity().convertTo(targetUnit));
        record("CONVERT", result);
        return result;
    }

    @Override
    public <U extends IMeasurable> QuantityModel<U> add(
            QuantityModel<U> first, QuantityModel<U> second, U targetUnit) {
        requireOperands(first, second);
        if (targetUnit == null) {
            throw new IllegalArgumentException("Target unit cannot be null");
        }

        Quantity<U> result = first.quantity().add(second.quantity(), targetUnit);
        QuantityModel<U> model = new QuantityModel<>(result);
        record("ADD", model);
        return model;
    }

    @Override
    public <U extends IMeasurable> QuantityModel<U> subtract(
            QuantityModel<U> first, QuantityModel<U> second, U targetUnit) {
        requireOperands(first, second);
        if (targetUnit == null) {
            throw new IllegalArgumentException("Target unit cannot be null");
        }

        Quantity<U> result =
                first.quantity().subtract(second.quantity(), targetUnit);
        QuantityModel<U> model = new QuantityModel<>(result);
        record("SUBTRACT", model);
        return model;
    }

    @Override
    public <U extends IMeasurable> double divide(
            QuantityModel<U> first, QuantityModel<U> second) {
        requireOperands(first, second);
        double result = first.quantity().divide(second.quantity());
        repository.save(QuantityMeasurementEntity.pending(
                "DIVIDE", result, "RATIO"));
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuantityMeasurementEntity> getMeasurementHistory() {
        return repository.findAll();
    }

    private void record(String operation, QuantityModel<?> measurement) {
        repository.save(QuantityMeasurementEntity.pending(
                operation, measurement.value(), measurement.unit().getUnitName()));
    }

    private static void requireOperands(
            QuantityModel<?> first, QuantityModel<?> second) {
        if (first == null || second == null) {
            throw new IllegalArgumentException("Quantities cannot be null");
        }
    }
}
