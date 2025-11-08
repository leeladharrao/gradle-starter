package com.example.demo.util;

import com.example.demo.config.KafkaTopicConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.avro.generic.GenericRecord;
import org.apache.avro.io.BinaryEncoder;
import org.apache.avro.io.DatumWriter;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.generic.GenericDatumWriter;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.admin.TopicDescription;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

@Component
public class KafkaProducerUtil {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String bootstrapServers;
    private final ObjectMapper objectMapper;
    private final KafkaTopicConfig topicConfig;
    private final AvroRecordBuilder avroRecordBuilder;
    private final Map<String, Producer<String, byte[]>> avroProducers = new HashMap<>();
    private final Map<String, AdminClient> adminClients = new HashMap<>();

    @Autowired
    public KafkaProducerUtil(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${spring.kafka.bootstrap-servers:localhost:9092}") String bootstrapServers,
            KafkaTopicConfig topicConfig,
            AvroRecordBuilder avroRecordBuilder) {
        this.kafkaTemplate = kafkaTemplate;
        this.bootstrapServers = bootstrapServers;
        this.objectMapper = new ObjectMapper();
        this.topicConfig = topicConfig;
        this.avroRecordBuilder = avroRecordBuilder;
    }

    /**
     * Initialize connection to a Kafka topic
     * @param topicKey The topic key from configuration (e.g., "user-events")
     */
    public void initTopic(String topicKey) {
        try {
            KafkaTopicConfig.TopicConfig config = topicConfig.getTopicConfig(topicKey);
            if (config == null) {
                throw new RuntimeException("Topic configuration not found for key: " + topicKey);
            }

            String topicName = config.getName();
            
            // Initialize AdminClient for topic management
            Properties adminProps = new Properties();
            adminProps.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
            AdminClient adminClient = AdminClient.create(adminProps);
            adminClients.put(topicKey, adminClient);

            // Check if topic exists, create if not
            try {
                adminClient.describeTopics(Collections.singletonList(topicName))
                    .all().get();
                // Topic exists
            } catch (ExecutionException e) {
                // Topic doesn't exist, create it
                NewTopic newTopic = new NewTopic(topicName, 
                    config.getPartitions() != null ? config.getPartitions() : 1,
                    config.getReplicationFactor() != null ? config.getReplicationFactor().shortValue() : (short) 1);
                adminClient.createTopics(Collections.singletonList(newTopic)).all().get();
            }

            // Initialize Avro producer for this topic
            Properties props = new Properties();
            props.put("bootstrap.servers", bootstrapServers);
            props.put("key.serializer", StringSerializer.class.getName());
            props.put("value.serializer", "org.apache.kafka.common.serialization.ByteArraySerializer");
            props.put("acks", "all");
            props.put("retries", 3);
            props.put("max.in.flight.requests.per.connection", 1);
            props.put("enable.idempotence", true);

            Producer<String, byte[]> producer = new KafkaProducer<>(props);
            avroProducers.put(topicKey, producer);

        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize topic: " + topicKey, e);
        }
    }

    /**
     * Build payload as GenericRecord from JSON string
     * @param jsonString JSON string to convert to Avro
     * @return GenericRecord
     */
    public GenericRecord buildPayload(String jsonString) {
        try {
            return avroRecordBuilder.buildFromJson(jsonString);
        } catch (Exception e) {
            throw new RuntimeException("Failed to build payload from JSON", e);
        }
    }

    /**
     * Build payload as GenericRecord from data map
     * @param messageData Data map
     * @return GenericRecord
     */
    public GenericRecord buildPayload(Map<String, String> messageData) {
        try {
            return avroRecordBuilder.buildSnapshotEvent(messageData);
        } catch (Exception e) {
            throw new RuntimeException("Failed to build payload from data map", e);
        }
    }

    /**
     * Publish message to Kafka with headers
     * @param topicKey Topic key from configuration
     * @param payload GenericRecord payload
     * @param additionalHeaders Additional Kafka headers (merged with default headers)
     */
    public void publish(String topicKey, GenericRecord payload, Map<String, String> additionalHeaders) {
        try {
            KafkaTopicConfig.TopicConfig config = topicConfig.getTopicConfig(topicKey);
            if (config == null) {
                throw new RuntimeException("Topic configuration not found for key: " + topicKey);
            }

            String topicName = config.getName();
            Producer<String, byte[]> producer = avroProducers.get(topicKey);
            
            if (producer == null) {
                throw new RuntimeException("Topic not initialized. Call initTopic() first for: " + topicKey);
            }

            // Serialize Avro record
            byte[] avroBytes = serializeAvro(payload);

            // Merge default headers with additional headers
            Map<String, String> headers = new HashMap<>(config.getDefaultHeaders());
            if (additionalHeaders != null) {
                headers.putAll(additionalHeaders);
            }

            // Create Kafka headers
            List<Header> kafkaHeaders = new ArrayList<>();
            for (Map.Entry<String, String> header : headers.entrySet()) {
                kafkaHeaders.add(new RecordHeader(header.getKey(), header.getValue().getBytes()));
            }

            // Create producer record with headers
            ProducerRecord<String, byte[]> record = new ProducerRecord<>(topicName, null, null, null, avroBytes, kafkaHeaders);
            
            // Send and wait for completion
            Future<RecordMetadata> future = producer.send(record);
            future.get();

        } catch (Exception e) {
            throw new RuntimeException("Failed to publish message to topic: " + topicKey, e);
        }
    }

    /**
     * Publish message to Kafka with default headers only
     * @param topicKey Topic key from configuration
     * @param payload GenericRecord payload
     */
    public void publish(String topicKey, GenericRecord payload) {
        publish(topicKey, payload, null);
    }

    /**
     * Send raw JSON message (no Avro conversion)
     * @param topicKey Topic key from configuration
     * @param jsonString Raw JSON string
     * @param additionalHeaders Additional Kafka headers
     */
    public void sendJsonMessage(String topicKey, String jsonString, Map<String, String> additionalHeaders) {
        try {
            KafkaTopicConfig.TopicConfig config = topicConfig.getTopicConfig(topicKey);
            if (config == null) {
                throw new RuntimeException("Topic configuration not found for key: " + topicKey);
            }

            String topicName = config.getName();
            
            // Parse JSON to object
            Object message = objectMapper.readValue(jsonString, Object.class);

            // Merge headers
            Map<String, String> headers = new HashMap<>(config.getDefaultHeaders());
            if (additionalHeaders != null) {
                headers.putAll(additionalHeaders);
            }

            // Send with headers
            sendMessageWithHeaders(topicName, message, headers);

        } catch (Exception e) {
            throw new RuntimeException("Failed to send JSON message", e);
        }
    }

    /**
     * Send raw JSON message with default headers only
     * @param topicKey Topic key from configuration
     * @param jsonString Raw JSON string
     */
    public void sendJsonMessage(String topicKey, String jsonString) {
        sendJsonMessage(topicKey, jsonString, null);
    }

    // Legacy methods for backward compatibility
    public void sendMessage(String topic, Object message) {
        try {
            if (message instanceof GenericRecord) {
                sendAvroMessage(topic, (GenericRecord) message);
            } else {
                sendJsonMessage(topic, message);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to send message to Kafka topic: " + topic, e);
        }
    }

    private void sendAvroMessage(String topic, GenericRecord avroRecord) {
        try {
            byte[] avroBytes = serializeAvro(avroRecord);
            
            Properties props = new Properties();
            props.put("bootstrap.servers", bootstrapServers);
            props.put("key.serializer", StringSerializer.class.getName());
            props.put("value.serializer", "org.apache.kafka.common.serialization.ByteArraySerializer");
            props.put("acks", "all");
            props.put("retries", 3);
            
            try (Producer<String, byte[]> producer = new KafkaProducer<>(props)) {
                ProducerRecord<String, byte[]> record = new ProducerRecord<>(topic, avroBytes);
                Future<RecordMetadata> future = producer.send(record);
                future.get();
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to send Avro message to Kafka", e);
        }
    }

    private byte[] serializeAvro(GenericRecord avroRecord) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        BinaryEncoder encoder = EncoderFactory.get().binaryEncoder(outputStream, null);
        DatumWriter<GenericRecord> writer = new GenericDatumWriter<>(avroRecord.getSchema());
        writer.write(avroRecord, encoder);
        encoder.flush();
        outputStream.close();
        return outputStream.toByteArray();
    }

    private void sendJsonMessage(String topic, Object message) {
        try {
            CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, message);
            future.get();
        } catch (Exception e) {
            throw new RuntimeException("Failed to send JSON message to Kafka", e);
        }
    }

    private void sendMessageWithHeaders(String topic, Object message, Map<String, String> headers) {
        try {
            // Serialize message to JSON bytes
            byte[] messageBytes = objectMapper.writeValueAsBytes(message);
            
            // Create Kafka headers
            List<Header> kafkaRecordHeaders = new ArrayList<>();
            headers.forEach((key, value) -> {
                kafkaRecordHeaders.add(new RecordHeader(key, value.getBytes()));
            });
            
            // Create producer for JSON messages with headers
            Properties props = new Properties();
            props.put("bootstrap.servers", bootstrapServers);
            props.put("key.serializer", StringSerializer.class.getName());
            props.put("value.serializer", "org.apache.kafka.common.serialization.ByteArraySerializer");
            props.put("acks", "all");
            props.put("retries", 3);
            
            try (Producer<String, byte[]> producer = new KafkaProducer<>(props)) {
                ProducerRecord<String, byte[]> producerRecord = 
                    new ProducerRecord<>(null, null, topic, messageBytes, kafkaRecordHeaders);
                Future<RecordMetadata> future = producer.send(producerRecord);
                future.get();
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to send message with headers to Kafka", e);
        }
    }

    /**
     * Cleanup resources
     */
    public void cleanup() {
        avroProducers.values().forEach(Producer::close);
        avroProducers.clear();
        adminClients.values().forEach(AdminClient::close);
        adminClients.clear();
    }
}

