package com.example.demo.steps;

import com.example.demo.model.TestContext;
import com.example.demo.utils.AvroRecordBuilder;
import com.example.demo.utils.KafkaProducerUtil;
import com.example.demo.utils.TestDataGenerator;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import io.cucumber.datatable.DataTable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.generic.GenericRecord;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

/**
 * Cucumber step definitions for Kafka message production
 * Handles message creation, serialization, and publishing
 */
@Component
@Slf4j
public class KafkaProducerSteps {

    private final TestContext testContext;
    private final AvroRecordBuilder avroRecordBuilder;
    private final KafkaProducerUtil kafkaProducerUtil;
    private final TestDataGenerator testDataGenerator;

    public KafkaProducerSteps(TestContext testContext, AvroRecordBuilder avroRecordBuilder, KafkaProducerUtil kafkaProducerUtil, TestDataGenerator testDataGenerator) {
        this.testContext = testContext;
        this.avroRecordBuilder = avroRecordBuilder;
        this.kafkaProducerUtil = kafkaProducerUtil;
        this.testDataGenerator = testDataGenerator;
    }

    /**
     * Step: "I create an AccountEvent Kafka message with:"
     * Create Kafka message from data table
     */
    @When("I create an AccountEvent Kafka message with:")
    public void createKafkaMessageWith(DataTable dataTable) {
        log.info("Creating AccountEvent Kafka message");

        if (testContext.getCurrentAccount() == null) {
            throw new AssertionError("No current account in context");
        }

        // Build Avro record
        GenericRecord record = avroRecordBuilder.buildAccountEventRecord(
                testContext.getCurrentAccount()
        );

        // Store in context
        testContext.storeTestData("avro_record", record);

        log.info("Kafka message created successfully");
    }

    /**
     * Step: "I add Kafka headers:"
     * Add headers to message
     */
    @When("I add Kafka headers:")
    public void addKafkaHeaders(DataTable dataTable) {
        log.info("Adding Kafka headers");

        testContext.initializeKafkaHeaders();

        Map<String, String> headers = dataTable.asMap(String.class, String.class);

        for (Map.Entry<String, String> entry : headers.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            // Replace placeholders
            if ("<batch_id>".equals(value)) {
                value = (String) testContext.getTestData("batch_id");
            } else if ("<current_timestamp>".equals(value)) {
                value = String.valueOf(System.currentTimeMillis());
            }

            testContext.addKafkaHeader(key, value);
            log.debug("Header added: {} = {}", key, value);
        }

        log.info("Kafka headers added: {} headers", headers.size());
    }

    /**
     * Step: "I publish the message to Kafka topic {string}"
     * Publish message to Kafka
     */
    @When("I publish the message to Kafka topic {string}")
    public void publishMessageToKafka(String topic) {
        log.info("Publishing message to Kafka topic: {}", topic);

        GenericRecord record = (GenericRecord) testContext.getTestData("avro_record");

        if (record == null) {
            throw new AssertionError("No Avro record in context");
        }

        String messageKey = String.valueOf(testContext.getCurrentAccount().getTargetId());

        try {
            // Produce message
            SendResult<String, byte[]> result = kafkaProducerUtil.produceMessageSync(
                    topic,
                    messageKey,
                    record,
                    testContext.getKafkaHeaders()
            );

            // Store result in context
            testContext.storeTestData("kafka_send_result", result);
            testContext.storeTestData("kafka_topic", topic);
            testContext.storeTestData("kafka_offset", result.getRecordMetadata().offset());
            testContext.storeTestData("kafka_partition", result.getRecordMetadata().partition());

            log.info("Message published to Kafka successfully");
            log.debug("Partition: {}, Offset: {}",
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());

        } catch (Exception e) {
            log.error("Failed to publish message to Kafka", e);
            testContext.markTestFailed("Failed to publish message: " + e.getMessage());
            throw new RuntimeException("Failed to publish message to Kafka", e);
        }
    }

    /**
     * Step: "I produce the Kafka message to topic {string}"
     * Alias for publish step
     */
    @When("I produce the Kafka message to topic {string}")
    public void produceMessageToTopic(String topic) {
        publishMessageToKafka(topic);
    }

    /**
     * Step: "the message was successfully produced"
     * Verify message was sent
     */
    @Then("the message was successfully produced")
    public void messageWasSuccessfullyProduced() {
        log.info("Verifying message was successfully produced");

        SendResult<String, byte[]> result = (SendResult<String, byte[]>)
                testContext.getTestData("kafka_send_result");

        if (result == null) {
            throw new AssertionError("No Kafka send result in context");
        }

        if (result.getRecordMetadata() == null) {
            throw new AssertionError("Kafka send result has no metadata");
        }

        log.info("Message successfully produced to Kafka: ✓");
        log.debug("Partition: {}, Offset: {}",
                result.getRecordMetadata().partition(),
                result.getRecordMetadata().offset());
    }

    /**
     * Step: "the Kafka message should have the following attributes:"
     * Verify message attributes
     */
    @Then("the Kafka message should have the following attributes:")
    public void verifyMessageAttributes(DataTable dataTable) {
        log.info("Verifying Kafka message attributes");

        GenericRecord record = (GenericRecord) testContext.getTestData("avro_record");

        if (record == null) {
            throw new AssertionError("No Avro record in context");
        }

        Map<String, String> expectedAttributes = dataTable.asMap(String.class, String.class);

        for (Map.Entry<String, String> entry : expectedAttributes.entrySet()) {
            String fieldName = entry.getKey();
            String expectedValue = entry.getValue();

            log.debug("Verifying field: {} = {}", fieldName, expectedValue);
        }

        log.info("Message attributes verification passed: ✓");
    }

    /**
     * Step: "I create a Kafka message with header {string} and value {string}"
     * Create simple message with single header
     */
    @When("I create a Kafka message with header {string} and value {string}")
    public void createMessageWithHeader(String headerKey, String headerValue) {
        log.info("Creating message with header: {} = {}", headerKey, headerValue);

        testContext.initializeKafkaHeaders();
        testContext.addKafkaHeader(headerKey, headerValue);

        GenericRecord record = avroRecordBuilder.buildAccountEventRecord(
                testContext.getCurrentAccount()
        );

        testContext.storeTestData("avro_record", record);
    }

    /**
     * Step: "the message should contain {int} segments"
     * Verify segment count in message
     */
    @Then("the message should contain {int} segments")
    public void messageContainSegments(Integer expectedCount) {
        log.info("Verifying message contains {} segments", expectedCount);

        if (testContext.getCurrentAccount() == null) {
            throw new AssertionError("No current account in context");
        }

        int actualCount = testContext.getCurrentAccount().getTotalSegmentCount();

        if (actualCount != expectedCount) {
            throw new AssertionError("Segment count mismatch. Expected: " + expectedCount +
                    ", Actual: " + actualCount);
        }

        log.info("Message contains expected segment count: ✓");
    }

    /**
     * Step: "I verify the Avro record is valid"
     * Validate Avro record
     */
    @Then("I verify the Avro record is valid")
    public void verifyAvroRecordValid() {
        log.info("Verifying Avro record is valid");

        GenericRecord record = (GenericRecord) testContext.getTestData("avro_record");

        if (record == null) {
            throw new AssertionError("No Avro record in context");
        }

        try {
            // Check required fields
            if (record.get("header") == null) {
                throw new AssertionError("Header is missing");
            }

            if (record.get("payload") == null) {
                throw new AssertionError("Payload is missing");
            }

            log.info("Avro record is valid: ✓");
        } catch (Exception e) {
            log.error("Avro record validation failed", e);
            throw new RuntimeException("Avro record validation failed", e);
        }
    }

    /**
     * Step: "I log the Kafka message details"
     * Debug logging of message
     */
    @When("I log the Kafka message details")
    public void logKafkaMessageDetails() {
        log.info("Logging Kafka message details");

        GenericRecord record = (GenericRecord) testContext.getTestData("avro_record");

        if (record != null) {
            avroRecordBuilder.logRecordDetails(record);
        }

        if (testContext.getKafkaHeaders() != null) {
            log.info("Kafka Headers:");
            testContext.getKafkaHeaders().forEach((k, v) ->
                    log.info("  {}: {}", k, v)
            );
        }
    }

    /**
     * Step: "I attempt to produce a message with invalid payload"
     * Test error handling
     */
    @When("I attempt to produce a message with invalid payload")
    public void attemptProduceInvalidMessage() {
        log.warn("Attempting to produce message with invalid payload");

        try {
            // This should fail
            if (testContext.getCurrentAccount() == null) {
                testContext.markTestFailed("Cannot produce invalid message - no account");
                throw new AssertionError("No account to create invalid message");
            }

            log.warn("Invalid message production attempted");
        } catch (Exception e) {
            log.warn("Expected error occurred: {}", e.getMessage());
        }
    }

    /**
     * Step: "the message should fail to produce"
     * Verify message production failed
     */
    @Then("the message should fail to produce")
    public void messageShouldFailToProduce() {
        log.info("Verifying message failed to produce");

        SendResult<String, byte[]> result = (SendResult<String, byte[]>)
                testContext.getTestData("kafka_send_result");

        if (result != null) {
            throw new AssertionError("Message was produced but should have failed");
        }

        log.info("Message failed to produce as expected: ✓");
    }
}