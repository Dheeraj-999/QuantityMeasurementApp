package com.quantitymeasurement.controller;

import com.quantitymeasurement.IMeasurable;
import com.quantitymeasurement.dto.ComparisonResponse;
import com.quantitymeasurement.dto.DivisionResponse;
import com.quantitymeasurement.dto.MeasurementHistoryResponse;
import com.quantitymeasurement.dto.QuantityArithmeticRequest;
import com.quantitymeasurement.dto.QuantityConversionRequest;
import com.quantitymeasurement.dto.QuantityPairRequest;
import com.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.quantitymeasurement.mapping.QuantityMeasurementMapper;
import com.quantitymeasurement.model.QuantityModel;
import com.quantitymeasurement.dto.QuantityDTO;
import com.quantitymeasurement.service.QuantityMeasurementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST API and application-layer facade for quantity operations.
 */
@RestController
@RequestMapping("/api/measurements")
@Tag(name = "Quantity measurements")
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

    @PostMapping(
            path = "/compare",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "Compare two measurements")
    public ComparisonResponse compareRequest(
            @Valid @RequestBody QuantityPairRequest request) {
        return new ComparisonResponse(compare(request.first(), request.second()));
    }

    @PostMapping(
            path = "/convert",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "Convert a measurement to another unit")
    public QuantityDTO convertRequest(
            @Valid @RequestBody QuantityConversionRequest request) {
        return convert(request.measurement(), request.targetUnitName());
    }

    @PostMapping(
            path = "/add",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "Add two measurements")
    public QuantityDTO addRequest(
            @Valid @RequestBody QuantityArithmeticRequest request) {
        return request.targetUnitName() == null
                ? add(request.first(), request.second())
                : add(request.first(), request.second(), request.targetUnitName());
    }

    @PostMapping(
            path = "/subtract",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "Subtract two measurements")
    public QuantityDTO subtractRequest(
            @Valid @RequestBody QuantityArithmeticRequest request) {
        return request.targetUnitName() == null
                ? subtract(request.first(), request.second())
                : subtract(
                        request.first(), request.second(), request.targetUnitName());
    }

    @PostMapping(
            path = "/divide",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "Divide two measurements")
    public DivisionResponse divideRequest(
            @Valid @RequestBody QuantityPairRequest request) {
        return new DivisionResponse(divide(request.first(), request.second()));
    }

    @GetMapping(
            path = "/history",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @Operation(summary = "Retrieve operation history")
    public List<MeasurementHistoryResponse> history() {
        return getMeasurementHistory().stream()
                .map(measurement -> new MeasurementHistoryResponse(
                        measurement.id(),
                        measurement.operation(),
                        measurement.value(),
                        measurement.unitName(),
                        measurement.createdAt()))
                .toList();
    }
}
