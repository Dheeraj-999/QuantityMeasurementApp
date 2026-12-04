package com.quantitymeasurement.service;

import com.quantitymeasurement.IMeasurable;
import com.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.quantitymeasurement.model.QuantityModel;

import java.util.List;

public interface QuantityMeasurementService {

    <U extends IMeasurable> boolean compare(
            QuantityModel<U> first, QuantityModel<U> second);

    <U extends IMeasurable> QuantityModel<U> convert(
            QuantityModel<U> measurement, U targetUnit);

    <U extends IMeasurable> QuantityModel<U> add(
            QuantityModel<U> first, QuantityModel<U> second, U targetUnit);

    <U extends IMeasurable> QuantityModel<U> subtract(
            QuantityModel<U> first, QuantityModel<U> second, U targetUnit);

    <U extends IMeasurable> double divide(
            QuantityModel<U> first, QuantityModel<U> second);

    List<QuantityMeasurementEntity> getMeasurementHistory();
}
