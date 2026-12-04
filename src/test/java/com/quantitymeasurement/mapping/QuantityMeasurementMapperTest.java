package com.quantitymeasurement.mapping;

import com.quantitymeasurement.IMeasurable;
import com.quantitymeasurement.LengthUnit;
import com.quantitymeasurement.dto.QuantityDTO;
import com.quantitymeasurement.model.QuantityModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuantityMeasurementMapperTest {

    private final QuantityMeasurementMapper mapper =
            new QuantityMeasurementMapper();

    @Test
    void shouldMapDtoToModelAndBack() {
        QuantityModel<IMeasurable> model =
                mapper.toModel(new QuantityDTO(1.0, "feet"));

        assertEquals(LengthUnit.FEET, model.unit());
        assertEquals(new QuantityDTO(1.0, "FEET"), mapper.toDto(model));
    }

    @Test
    void shouldRejectUnknownUnitsAndNullDtos() {
        assertThrows(IllegalArgumentException.class,
                () -> mapper.toModel(new QuantityDTO(1.0, "widgets")));
        assertThrows(IllegalArgumentException.class,
                () -> mapper.toModel(null));
        assertThrows(IllegalArgumentException.class,
                () -> mapper.resolveUnit(" "));
    }
}
