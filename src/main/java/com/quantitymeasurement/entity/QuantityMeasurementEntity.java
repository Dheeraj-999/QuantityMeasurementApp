package com.quantitymeasurement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;

/**
 * JPA entity for a persisted quantity operation result.
 */
@Entity
@Table(name = "quantity_measurement_history")
public class QuantityMeasurementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 32)
    private String operation;

    @Column(name = "measurement_value", nullable = false)
    private double value;

    @Column(name = "unit_name", nullable = false, length = 64)
    private String unitName;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected QuantityMeasurementEntity() {
    }

    public QuantityMeasurementEntity(
            long id,
            String operation,
            double value,
            String unitName,
            Instant createdAt) {
        if (id < 0) {
            throw new IllegalArgumentException("Id cannot be negative");
        }
        if (operation == null || operation.isBlank()) {
            throw new IllegalArgumentException("Operation cannot be blank");
        }
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Value must be finite");
        }
        if (unitName == null || unitName.isBlank()) {
            throw new IllegalArgumentException("Unit name cannot be blank");
        }

        this.id = id == 0 ? null : id;
        this.operation = operation.trim();
        this.value = value;
        this.unitName = unitName.trim();
        this.createdAt = createdAt;
    }

    public QuantityMeasurementEntity(
            long id, String operation, double value, String unitName) {
        this(id, operation, value, unitName,
                id == 0 ? null : Instant.now());
    }

    public static QuantityMeasurementEntity pending(
            String operation, double value, String unitName) {
        return new QuantityMeasurementEntity(
                0, operation, value, unitName, null);
    }

    @PrePersist
    void setCreationTimeIfMissing() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public long id() {
        return id == null ? 0 : id;
    }

    public String operation() {
        return operation;
    }

    public double value() {
        return value;
    }

    public String unitName() {
        return unitName;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof QuantityMeasurementEntity that)) {
            return false;
        }
        if (id != null || that.id != null) {
            return Objects.equals(id, that.id);
        }
        return Double.compare(value, that.value) == 0
                && Objects.equals(operation, that.operation)
                && Objects.equals(unitName, that.unitName)
                && Objects.equals(createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
        return id == null
                ? Objects.hash(operation, value, unitName, createdAt)
                : id.hashCode();
    }
}
