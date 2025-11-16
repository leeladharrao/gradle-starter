package com.example.demo.exceptions;

public class PostgresQueryException extends IntegrationTestException {
    public PostgresQueryException(String message) {
        super(message);
    }

    public PostgresQueryException(String message, Throwable cause) {
        super(message, cause);
    }
}
