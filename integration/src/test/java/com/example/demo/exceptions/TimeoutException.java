package com.example.demo.exceptions;

public class TimeoutException extends IntegrationTestException {
    public TimeoutException(String message) {
        super(message);
    }

    public TimeoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
