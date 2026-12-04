package com.quantitymeasurement.model;

import com.quantitymeasurement.IMeasurable;
import com.quantitymeasurement.Quantity;

public record QuantityModel<U extends IMeasurable>(Quantity<U> quantity) {

    public QuantityModel {
        if (quantity == null) {
            throw new IllegalArgumentException("Quantity cannot be null");
        }
    }

    public double value() {
        return quantity.getValue();
    }

    public U unit() {
        return quantity.getUnit();
    }
}
