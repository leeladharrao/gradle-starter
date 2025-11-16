package com.example.demo.exceptions;

public class DB2QueryException extends IntegrationTestException {
    public DB2QueryException(String message) {
        super(message);
    }

    public DB2QueryException(String message, Throwable cause) {
        super(message, cause);
    }
}
