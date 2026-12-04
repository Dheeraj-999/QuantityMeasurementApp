package com.quantitymeasurement.exception;

/**
 * Reports a database failure while preserving its underlying JDBC cause.
 */
public class QuantityMeasurementPersistenceException extends RuntimeException {

    public QuantityMeasurementPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
