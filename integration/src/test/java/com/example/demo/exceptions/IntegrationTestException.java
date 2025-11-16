package com.example.demo.exceptions;

public class IntegrationTestException extends RuntimeException {
    public IntegrationTestException(String message) {
        super(message);
    }

    public IntegrationTestException(String message, Throwable cause) {
        super(message, cause);
    }
}


