package com.example.demo.steps;

import com.example.demo.db.Db2Helper;
import com.example.demo.service.KafkaPublisherService;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

/**
 * Step definitions for Kafka → DB2 integration tests.
 * 
 * These steps are completely isolated from the main application.
 */
public class KafkaDb2StepDefinitions {

    private static final Logger log = LoggerFactory.getLogger(KafkaDb2StepDefinitions.class);

    @Autowired
    private KafkaPublisherService kafkaPublisherService;

    @Autowired
    private Db2Helper db2Helper;

    private Map<String, Object> messageData;
    private String currentTopicKey;

    @Given("a Kafka message with dynamic values")
    public void aKafkaMessageWithDynamicValues(DataTable dataTable) {
        messageData = new HashMap<>();
        Map<String, String> stringMap = dataTable.asMap(String.class, String.class);
        // Convert string values to appropriate types
        stringMap.forEach((key, value) -> {
            // Try to parse as number if possible
            if (value.matches("^-?\\d+$")) {
                messageData.put(key, Long.parseLong(value));
            } else if (value.matches("^-?\\d+\\.\\d+$")) {
                messageData.put(key, Double.parseDouble(value));
            } else {
                messageData.put(key, value);
            }
        });
        log.info("Created message data: {}", messageData);
    }


    @Given("initialize Kafka topic {string}")
    public void initializeKafkaTopic(String topicKey) {
        this.currentTopicKey = topicKey;
        try {
            kafkaPublisherService.initializeTopic(topicKey);
            log.info("Initialized Kafka topic: {}", topicKey);
        } catch (Exception e) {
            log.error("Failed to initialize Kafka topic: {}", topicKey, e);
            throw new RuntimeException("Failed to initialize Kafka topic: " + topicKey, e);
        }
    }

    @When("the message is sent to Kafka topic {string}")
    public void theMessageIsSentToKafkaTopic(String topic) {
        this.currentTopicKey = topic;
        try {
            log.info("Building and publishing Avro message to topic: {}", topic);
            kafkaPublisherService.buildAndPublishAvroMessage(topic, messageData);
            log.info("Successfully published message to topic: {}", topic);
        } catch (Exception e) {
            log.error("Failed to send Kafka message to topic: {}", topic, e);
            throw new RuntimeException("Failed to send Kafka message", e);
        }
    }

    @When("build payload from JSON and publish to topic {string}")
    public void buildPayloadFromJSONAndPublishToTopic(String topicKey) {
        this.currentTopicKey = topicKey;
        try {
            log.info("Building payload from JSON and publishing to topic: {}", topicKey);
            // For now, we'll need to parse JSON manually or use a JSON parser
            // This is a placeholder - you may need to implement JSON parsing
            throw new UnsupportedOperationException("JSON to Avro conversion from string not yet implemented. Use data table instead.");
        } catch (Exception e) {
            log.error("Failed to build and publish message", e);
            throw new RuntimeException("Failed to build and publish message", e);
        }
    }

    @When("build payload from JSON and publish to topic {string} with headers")
    public void buildPayloadFromJSONAndPublishToTopicWithHeaders(String topicKey, DataTable headersTable) {
        this.currentTopicKey = topicKey;
        try {
            Map<String, String> headers = headersTable.asMap(String.class, String.class);
            log.info("Building payload from JSON and publishing to topic: {} with headers: {}", topicKey, headers);
            // Similar to above - needs JSON parsing implementation
            throw new UnsupportedOperationException("JSON to Avro conversion from string not yet implemented. Use data table instead.");
        } catch (Exception e) {
            log.error("Failed to build and publish message with headers", e);
            throw new RuntimeException("Failed to build and publish message with headers", e);
        }
    }

    @When("publish raw JSON message to topic {string}")
    public void publishRawJSONMessageToTopic(String topicKey) {
        this.currentTopicKey = topicKey;
        log.warn("Raw JSON publishing not yet implemented. Use Avro messages instead.");
        throw new UnsupportedOperationException("Raw JSON publishing not yet implemented. Use Avro messages instead.");
    }

    @When("publish raw JSON message to topic {string} with headers")
    public void publishRawJSONMessageToTopicWithHeaders(String topicKey, DataTable headersTable) {
        this.currentTopicKey = topicKey;
        log.warn("Raw JSON publishing with headers not yet implemented. Use Avro messages instead.");
        throw new UnsupportedOperationException("Raw JSON publishing with headers not yet implemented. Use Avro messages instead.");
    }

    @Then("validate the record in DB2 with query {string}")
    public void validateTheRecordInDB2WithQuery(String query) {
        try {
            log.info("Validating DB2 record with query: {}", query);
            
            // Extract expected values from messageData
            Map<String, String> expectedData = new HashMap<>();
            if (messageData != null) {
                messageData.forEach((key, value) -> {
                    if (value != null) {
                        expectedData.put(key.toUpperCase(), value.toString());
                    }
                });
            }
            
            // Use Db2Helper to validate
            boolean isValid = db2Helper.validateQuery(query, expectedData);
            
            if (!isValid) {
                throw new AssertionError("DB2 validation failed for query: " + query);
            }
            
            log.info("✅ DB2 validation passed for query: {}", query);
        } catch (AssertionError e) {
            throw e;
        } catch (Exception e) {
            log.error("DB2 validation failed for query: {}", query, e);
            throw new RuntimeException("DB2 validation failed for query: " + query, e);
        }
    }
}

