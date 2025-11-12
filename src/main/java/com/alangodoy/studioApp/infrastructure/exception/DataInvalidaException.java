package com.alangodoy.studioApp.infrastructure.exception;

public class DataInvalidaException extends RuntimeException {
    public DataInvalidaException(String message) {
        super(message);
    }
}