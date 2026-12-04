package com.quantitymeasurement.service;

import com.quantitymeasurement.IMeasurable;
import com.quantitymeasurement.LengthUnit;
import com.quantitymeasurement.TemperatureUnit;
import com.quantitymeasurement.dto.QuantityDTO;
import com.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.quantitymeasurement.mapping.QuantityMeasurementMapper;
import com.quantitymeasurement.model.QuantityModel;
import com.quantitymeasurement.repository.InMemoryQuantityMeasurementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuantityMeasurementServiceImplTest {

    private InMemoryQuantityMeasurementRepository repository;
    private QuantityMeasurementServiceImpl service;
    private QuantityMeasurementMapper mapper;

    @BeforeEach
    void setUp() {
        repository = new InMemoryQuantityMeasurementRepository();
        service = new QuantityMeasurementServiceImpl(repository);
        mapper = new QuantityMeasurementMapper();
    }

    @Test
    void shouldCompareConvertAndRecordArithmeticResults() {
        QuantityModel<IMeasurable> oneFoot =
                mapper.toModel(new QuantityDTO(1.0, "FEET"));
        QuantityModel<IMeasurable> twelveInches =
                mapper.toModel(new QuantityDTO(12.0, "INCHES"));

        assertTrue(service.compare(oneFoot, twelveInches));
        assertTrue(service.getMeasurementHistory().isEmpty());

        QuantityModel<IMeasurable> converted =
                service.convert(oneFoot, LengthUnit.INCHES);
        QuantityModel<IMeasurable> sum =
                service.add(oneFoot, twelveInches, LengthUnit.FEET);
        QuantityModel<IMeasurable> difference =
                service.subtract(oneFoot, twelveInches, LengthUnit.INCHES);
        double ratio = service.divide(oneFoot, twelveInches);

        assertEquals(12.0, converted.value(), 0.0001);
        assertEquals(2.0, sum.value(), 0.0001);
        assertEquals(0.0, difference.value(), 0.0001);
        assertEquals(1.0, ratio, 0.0001);

        List<QuantityMeasurementEntity> history =
                service.getMeasurementHistory();
        assertEquals(List.of("CONVERT", "ADD", "SUBTRACT", "DIVIDE"),
                history.stream().map(QuantityMeasurementEntity::operation).toList());
        assertEquals("RATIO", history.get(3).unitName());
    }

    @Test
    void shouldNotRecordFailedArithmetic() {
        QuantityModel<IMeasurable> temperature =
                mapper.toModel(new QuantityDTO(100.0, "CELSIUS"));
        QuantityModel<IMeasurable> otherTemperature =
                mapper.toModel(new QuantityDTO(50.0, "CELSIUS"));
        QuantityModel<IMeasurable> zero =
                mapper.toModel(new QuantityDTO(0.0, "FEET"));
        QuantityModel<IMeasurable> length =
                mapper.toModel(new QuantityDTO(10.0, "FEET"));

        assertThrows(UnsupportedOperationException.class,
                () -> service.add(
                        temperature, otherTemperature, TemperatureUnit.CELSIUS));
        assertThrows(ArithmeticException.class,
                () -> service.divide(length, zero));
        assertTrue(service.getMeasurementHistory().isEmpty());
    }

    @Test
    void shouldRejectNullRepositoryAndOperands() {
        assertThrows(IllegalArgumentException.class,
                () -> new QuantityMeasurementServiceImpl(null));
        assertThrows(IllegalArgumentException.class,
                () -> service.compare(null, null));
    }
}
