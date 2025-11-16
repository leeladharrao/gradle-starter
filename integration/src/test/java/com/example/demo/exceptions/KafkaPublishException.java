package com.example.demo.exceptions;

public class KafkaPublishException extends IntegrationTestException {
    public KafkaPublishException(String message) {
        super(message);
    }

    public KafkaPublishException(String message, Throwable cause) {
        super(message, cause);
    }
}
