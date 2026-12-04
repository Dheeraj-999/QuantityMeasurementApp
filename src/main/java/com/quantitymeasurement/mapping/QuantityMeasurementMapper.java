package com.quantitymeasurement.mapping;

import com.quantitymeasurement.IMeasurable;
import com.quantitymeasurement.LengthUnit;
import com.quantitymeasurement.Quantity;
import com.quantitymeasurement.TemperatureUnit;
import com.quantitymeasurement.VolumeUnit;
import com.quantitymeasurement.WeightUnit;
import com.quantitymeasurement.dto.QuantityDTO;
import com.quantitymeasurement.model.QuantityModel;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Component
public class QuantityMeasurementMapper {

    private final Map<String, IMeasurable> units = createUnitMap();

    public QuantityModel<IMeasurable> toModel(QuantityDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Quantity DTO cannot be null");
        }
        IMeasurable unit = resolveUnit(dto.unitName());
        return new QuantityModel<>(new Quantity<>(dto.value(), unit));
    }

    public QuantityDTO toDto(QuantityModel<? extends IMeasurable> model) {
        if (model == null) {
            throw new IllegalArgumentException("Quantity model cannot be null");
        }
        return new QuantityDTO(model.value(), model.unit().getUnitName());
    }

    public IMeasurable resolveUnit(String unitName) {
        if (unitName == null || unitName.isBlank()) {
            throw new IllegalArgumentException("Unit name cannot be blank");
        }
        IMeasurable unit = units.get(unitName.trim().toUpperCase(Locale.ROOT));
        if (unit == null) {
            throw new IllegalArgumentException("Unsupported unit: " + unitName);
        }
        return unit;
    }

    private static Map<String, IMeasurable> createUnitMap() {
        Map<String, IMeasurable> registeredUnits = new HashMap<>();
        addUnits(registeredUnits, LengthUnit.values());
        addUnits(registeredUnits, WeightUnit.values());
        addUnits(registeredUnits, VolumeUnit.values());
        addUnits(registeredUnits, TemperatureUnit.values());
        return Map.copyOf(registeredUnits);
    }

    private static void addUnits(
            Map<String, IMeasurable> registeredUnits,
            IMeasurable[] measurableUnits) {
        for (IMeasurable unit : measurableUnits) {
            registeredUnits.put(
                    unit.getUnitName().toUpperCase(Locale.ROOT), unit);
        }
    }
}
