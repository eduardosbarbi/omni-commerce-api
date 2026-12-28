package com.eduardoScremimexample.omni_commerce_api.exception;

import org.springframework.http.HttpStatus;

import java.util.Objects;

public class BusinessRuleException extends RuntimeException {

    private final HttpStatus status;

    public BusinessRuleException(String message, HttpStatus status) {
        super(message);
        this.status = Objects.requireNonNull(status, "status must not be null");
        if (status != HttpStatus.CONFLICT && status != HttpStatus.UNPROCESSABLE_CONTENT) {
            throw new IllegalArgumentException("Business rule status must be 409 or 422");
        }
    }

    public HttpStatus getStatus() {
        return status;
    }
}
