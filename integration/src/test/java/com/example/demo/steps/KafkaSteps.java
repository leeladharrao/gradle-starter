package com.example.demo.steps;

import com.example.demo.builder.AvroMessageBuilder;
import com.example.demo.client.KafkaProducer;
import com.example.demo.config.ConfigProvider;
import com.example.demo.constants.ApplicationConstants;
import com.example.demo.context.TestContext;
import com.example.demo.utils.TestWaitUtils;
import io.cucumber.java.en.When;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Cucumber step definitions for Kafka operations
 * Handles message creation, production, and waiting for processing
 */
public class KafkaSteps {
    private static final Logger logger = LoggerFactory.getLogger(KafkaSteps.class);
    private final TestContext context;
    private final KafkaProducer kafkaProducer;
    private final ConfigProvider config;

    public KafkaSteps(TestContext context) {
        this.context = context;
        this.kafkaProducer = KafkaProducer.getInstance();
        this.config = ConfigProvider.getInstance();
    }

    /**
     * Step 2: Create Kafka message with user data + headers in Avro format
     * Example: When I create a Kafka message with the user data
     */
    @When("I create a Kafka message with the user data")
    public void createKafkaMessage() {
        String userId = context.getString(ApplicationConstants.CONTEXT_KEY_USER_ID);
        String segment = context.getString(ApplicationConstants.CONTEXT_KEY_SEGMENT);

        logger.info("Creating Kafka message for user: {} with segment: {}", userId, segment);

        // Build Avro message
        AvroMessageBuilder messageBuilder = new AvroMessageBuilder()
                .userId(userId)
                .accountId(userId)
                .segment(segment)
                .action(ApplicationConstants.KAFKA_ACTION_SYNC)
                .timestamp(System.currentTimeMillis())
                .addMetadata(ApplicationConstants.KAFKA_HEADER_SOURCE, ApplicationConstants.KAFKA_HEADER_VALUE_SOURCE_POSTGRES)
                .addMetadata("syncType", ApplicationConstants.KAFKA_SYNC_TYPE_FULL);

        // Validate message
        if (!messageBuilder.validate()) {
            throw new IllegalArgumentException(ApplicationConstants.ERROR_MESSAGE_VALIDATION_FAILED);
        }

        // Build complete message with headers
        Map<String, Object> message = messageBuilder.buildComplete();

        context.set(ApplicationConstants.CONTEXT_KEY_KAFKA_MESSAGE, message);
        context.set(ApplicationConstants.CONTEXT_KEY_KAFKA_MESSAGE_JSON, messageBuilder.buildJson());
        context.set(ApplicationConstants.CONTEXT_KEY_KAFKA_HEADERS, messageBuilder.buildHeaders());

        logger.info("Kafka message created: {}", message.get("value"));
    }

    /**
     * Alternative: Create Kafka messages for multiple users from context
     * Example: When I create Kafka messages for all users
     */
    @When("I create Kafka messages for all users")
    public void createKafkaMessagesForAllUsers() {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> users = (List<Map<String, Object>>) context.get(ApplicationConstants.CONTEXT_KEY_USERS);

        if (users == null || users.isEmpty()) {
            throw new IllegalStateException(ApplicationConstants.ERROR_NO_USERS_IN_CONTEXT);
        }

        logger.info("Creating Kafka messages for {} users", users.size());
        List<Map<String, Object>> messages = new ArrayList<>();

        for (Map<String, Object> user : users) {
            String userId = (String) user.get("id");
            String segment = (String) user.get("segment");

            AvroMessageBuilder messageBuilder = new AvroMessageBuilder()
                    .userId(userId)
                    .accountId(userId)
                    .segment(segment)
                    .action(ApplicationConstants.KAFKA_ACTION_SYNC)
                    .timestamp(System.currentTimeMillis())
                    .addMetadata(ApplicationConstants.KAFKA_HEADER_SOURCE, ApplicationConstants.KAFKA_HEADER_VALUE_SOURCE_POSTGRES)
                    .addMetadata("batchId", UUID.randomUUID().toString());

            if (!messageBuilder.validate()) {
                throw new IllegalArgumentException(ApplicationConstants.ERROR_MESSAGE_VALIDATION_FAILED + " for user: " + userId);
            }

            messages.add(messageBuilder.buildComplete());
            logger.debug("Message created for user: {}", userId);
        }

        context.set(ApplicationConstants.CONTEXT_KEY_KAFKA_MESSAGES, messages);
        logger.info("Created {} Kafka messages", messages.size());
    }

    /**
     * Step 3: Produce message to Kafka topic
     * Example: And I produce the message to topic "user-sync-events"
     */
    @When("I produce the message to topic {string}")
    public void produceMessageToKafka(String topic) {
        Map<String, Object> message = (Map<String, Object>) context.get(ApplicationConstants.CONTEXT_KEY_KAFKA_MESSAGE);

        if (message == null) {
            throw new IllegalStateException(ApplicationConstants.ERROR_KAFKA_MESSAGE_NOT_FOUND);
        }

        logger.info("Producing message to topic: {}", topic);

        String key = (String) message.get("key");
        String value = (String) message.get("value");
        @SuppressWarnings("unchecked")
        Map<String, String> headers = (Map<String, String>) message.get("headers");

        try {
            RecordMetadata metadata = kafkaProducer.sendMessage(topic, key, value, headers);

            context.set(ApplicationConstants.CONTEXT_KEY_KAFKA_RECORD_METADATA, metadata);
            context.set(ApplicationConstants.CONTEXT_KEY_KAFKA_TOPIC, topic);
            context.set(ApplicationConstants.CONTEXT_KEY_KAFKA_PARTITION, metadata.partition());
            context.set(ApplicationConstants.CONTEXT_KEY_KAFKA_OFFSET, metadata.offset());

            logger.info("Message produced successfully - Topic: {}, Partition: {}, Offset: {}",
                    topic, metadata.partition(), metadata.offset());

            kafkaProducer.flush();
            logger.debug("Kafka producer flushed");

        } catch (Exception e) {
            logger.error("Failed to produce message to Kafka", e);
            throw new RuntimeException("Kafka message production failed", e);
        }
    }

    /**
     * Alternative: Produce all messages in batch
     * Example: And I produce all messages to topic "user-sync-events"
     */
    @When("I produce all messages to topic {string}")
    public void produceAllMessagesToKafka(String topic) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> messages = (List<Map<String, Object>>) context.get(ApplicationConstants.CONTEXT_KEY_KAFKA_MESSAGES);

        if (messages == null || messages.isEmpty()) {
            throw new IllegalStateException(ApplicationConstants.ERROR_NO_KAFKA_MESSAGES_IN_CONTEXT);
        }

        logger.info("Producing {} messages to topic: {}", messages.size(), topic);
        List<RecordMetadata> allMetadata = new ArrayList<>();

        try {
            for (Map<String, Object> message : messages) {
                String key = (String) message.get("key");
                String value = (String) message.get("value");
                @SuppressWarnings("unchecked")
                Map<String, String> headers = (Map<String, String>) message.get("headers");

                RecordMetadata metadata = kafkaProducer.sendMessage(topic, key, value, headers);
                allMetadata.add(metadata);

                logger.debug("Message sent - Key: {}, Partition: {}, Offset: {}",
                        key, metadata.partition(), metadata.offset());
            }

            kafkaProducer.flush();
            logger.info("All {} messages produced and flushed", messages.size());

            context.set(ApplicationConstants.CONTEXT_KEY_KAFKA_ALL_METADATA, allMetadata);
            context.set(ApplicationConstants.CONTEXT_KEY_KAFKA_TOPIC, topic);
            context.set(ApplicationConstants.CONTEXT_KEY_MESSAGE_COUNT, messages.size());

        } catch (Exception e) {
            logger.error("Failed to produce messages to Kafka", e);
            throw new RuntimeException("Kafka batch production failed", e);
        }
    }

    /**
     * Step 3.5: Wait for application to process message
     * This is critical because Kafka consumption is asynchronous
     * Example: And I wait for the application to process the message
     */
    @When("I wait for the application to process the message")
    public void waitForMessageProcessing() {
        logger.info("Waiting for application to process the message");

        try {
            TestWaitUtils.waitForMessageProcessing();
            logger.info("Message processing complete");
        } catch (InterruptedException e) {
            logger.error("Interrupted while waiting for message processing", e);
            Thread.currentThread().interrupt();
            throw new RuntimeException("Message processing wait interrupted", e);
        }
    }

    /**
     * Wait for batch message processing
     * Example: And I wait for the application to process all messages
     */
    @When("I wait for the application to process all messages")
    public void waitForAllMessagesProcessing() {
        Integer messageCount = context.getInteger(ApplicationConstants.CONTEXT_KEY_MESSAGE_COUNT);
        if (messageCount == null) {
            messageCount = 1;
        }

        logger.info("Waiting for application to process {} messages", messageCount);

        try {
            TestWaitUtils.waitForBatchProcessing(messageCount);
            logger.info("Batch processing complete");
        } catch (InterruptedException e) {
            logger.error("Interrupted while waiting for batch processing", e);
            Thread.currentThread().interrupt();
            throw new RuntimeException("Batch processing wait interrupted", e);
        }
    }

    /**
     * Custom wait with specific timeout
     * Example: And I wait for processing up to {int} seconds
     */
    @When("I wait for processing up to {int} seconds")
    public void waitForProcessingWithTimeout(int seconds) {
        long timeoutMs = seconds * 1000L;
        logger.info("Waiting for processing with timeout: {} ms", timeoutMs);

        try {
            Thread.sleep(timeoutMs);
            logger.info("Wait complete");
        } catch (InterruptedException e) {
            logger.error("Interrupted while waiting", e);
            Thread.currentThread().interrupt();
            throw new RuntimeException("Wait interrupted", e);
        }
    }

    /**
     * Verify Kafka producer configuration
     * Example: And Kafka producer should be configured correctly
     */
    @When("Kafka producer should be configured correctly")
    public void verifyKafkaProducerConfiguration() {
        logger.info("Verifying Kafka producer configuration");

        String bootstrapServers = config.getKafkaBootstrapServers();
        logger.info("Kafka Bootstrap Servers: {}", bootstrapServers);

        if (bootstrapServers == null || bootstrapServers.isEmpty()) {
            throw new IllegalStateException("Kafka bootstrap servers not configured");
        }
    }

    /**
     * Log Kafka metadata for debugging
     */
    private void logMetadata(RecordMetadata metadata) {
        if (metadata != null) {
            logger.debug("Kafka Metadata - Topic: {}, Partition: {}, Offset: {}, Timestamp: {}",
                    metadata.topic(), metadata.partition(), metadata.offset(), metadata.timestamp());
        }
    }
}