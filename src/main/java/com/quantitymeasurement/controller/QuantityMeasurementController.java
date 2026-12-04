package com.quantitymeasurement.controller;

import com.quantitymeasurement.IMeasurable;
import com.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.quantitymeasurement.mapping.QuantityMeasurementMapper;
import com.quantitymeasurement.model.QuantityModel;
import com.quantitymeasurement.dto.QuantityDTO;
import com.quantitymeasurement.service.QuantityMeasurementService;

import java.util.List;

public class QuantityMeasurementController {

    private final QuantityMeasurementService service;
    private final QuantityMeasurementMapper mapper;

    public QuantityMeasurementController(
            QuantityMeasurementService service,
            QuantityMeasurementMapper mapper) {
        if (service == null || mapper == null) {
            throw new IllegalArgumentException(
                    "Service and mapper cannot be null");
        }
        this.service = service;
        this.mapper = mapper;
    }

    public boolean compare(QuantityDTO first, QuantityDTO second) {
        return service.compare(mapper.toModel(first), mapper.toModel(second));
    }

    public QuantityDTO convert(QuantityDTO measurement, String targetUnitName) {
        QuantityModel<IMeasurable> model = mapper.toModel(measurement);
        IMeasurable targetUnit = mapper.resolveUnit(targetUnitName);
        return mapper.toDto(service.convert(model, targetUnit));
    }

    public QuantityDTO add(QuantityDTO first, QuantityDTO second) {
        QuantityModel<IMeasurable> firstModel = mapper.toModel(first);
        QuantityModel<IMeasurable> secondModel = mapper.toModel(second);
        return mapper.toDto(service.add(
                firstModel, secondModel, firstModel.unit()));
    }

    public QuantityDTO add(
            QuantityDTO first, QuantityDTO second, String targetUnitName) {
        return mapper.toDto(service.add(
                mapper.toModel(first),
                mapper.toModel(second),
                mapper.resolveUnit(targetUnitName)));
    }

    public QuantityDTO subtract(QuantityDTO first, QuantityDTO second) {
        QuantityModel<IMeasurable> firstModel = mapper.toModel(first);
        QuantityModel<IMeasurable> secondModel = mapper.toModel(second);
        return mapper.toDto(service.subtract(
                firstModel, secondModel, firstModel.unit()));
    }

    public QuantityDTO subtract(
            QuantityDTO first, QuantityDTO second, String targetUnitName) {
        return mapper.toDto(service.subtract(
                mapper.toModel(first),
                mapper.toModel(second),
                mapper.resolveUnit(targetUnitName)));
    }

    public double divide(QuantityDTO first, QuantityDTO second) {
        return service.divide(mapper.toModel(first), mapper.toModel(second));
    }

    public List<QuantityMeasurementEntity> getMeasurementHistory() {
        return service.getMeasurementHistory();
    }
}
