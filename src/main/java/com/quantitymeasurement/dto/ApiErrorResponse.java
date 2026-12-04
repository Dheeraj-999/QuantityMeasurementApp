package com.quantitymeasurement.dto;

public record ApiErrorResponse(int status, String error, String message) {
}
