# Integration Tests Module

This module contains BDD functional test cases using Cucumber for testing Kafka event publishing and DB2 data validation.

## Setup

### Prerequisites
- Java 24
- Kafka broker running (default: localhost:9092)
- DB2 database accessible (configure connection in application.yaml)

### Configuration

Update `src/main/resources/application.yaml` with your Kafka and DB2 connection details:

```yaml
spring:
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}
    topics:
      user-events:
        name: ${KAFKA_TOPIC_USER_EVENTS:user-events}
        version: ${KAFKA_TOPIC_USER_EVENTS_VERSION:v1}
        partitions: ${KAFKA_TOPIC_USER_EVENTS_PARTITIONS:3}
        replication-factor: ${KAFKA_TOPIC_USER_EVENTS_REPLICATION:1}
        default-headers:
          message-type: "user-event"
          source: "integration-test"
          schema-version: "v1"
  datasource:
    url: ${DB2_JDBC_URL:jdbc:db2://localhost:50000/TESTDB}
    username: ${DB2_USERNAME:db2user}
    password: ${DB2_PASSWORD:db2pass}
```

Or set environment variables:
- `KAFKA_BOOTSTRAP_SERVERS`
- `KAFKA_TOPIC_USER_EVENTS`
- `KAFKA_TOPIC_USER_EVENTS_VERSION`
- `KAFKA_TOPIC_USER_EVENTS_PARTITIONS`
- `KAFKA_TOPIC_USER_EVENTS_REPLICATION`
- `DB2_JDBC_URL`
- `DB2_USERNAME`
- `DB2_PASSWORD`

### Running Tests

```bash
cd integration
../gradlew test
```

## Feature Files

### kafka-db2-validation.feature

Tests sending Kafka messages with Avro schema and validating data in DB2.

Example:
```gherkin
Feature: Send Kafka event and validate DB2 data

  @integration @kafka @db2 @avro
  Scenario: Send dynamic Avro or JSON message and verify DB2 record
    Given a Kafka message with dynamic values
      | eventName       | user-updated     |
      | myid        | 12345            |
      | myname      | User        |
      | mapid         | 12               |
      | mapname     | mapid12        |
    When the message is sent to Kafka topic "user-events"
    Then validate the record in DB2 with query "SELECT * FROM USER_TABLE WHERE myid = 12345"
```

### kafka-json-validation.feature

Tests sending raw JSON messages (with or without Avro conversion) and validating DB2 data.

#### Send Raw JSON (No Avro)
```gherkin
Scenario: Send raw JSON string message (no Avro) and validate DB2
  Given initialize Kafka topic "user-events"
  And send message to event:
    """
    {
      "header": {
        "eventName": "user-updated",
        "trigger": ["eventtrigger", "API"]
      },
      "payload": {
        "myid": 12345,
        "myname": "User",
        "present": [{"mapid": 12, "mapname": "mapid12"}]
      }
    }
    """
  When publish raw JSON message to topic "user-events"
  Then validate the record in DB2 with query "SELECT * FROM USER_TABLE WHERE myid = 12345"
```

#### Send JSON, Convert to Avro
```gherkin
Scenario: Send JSON message, convert to Avro and validate DB2
  Given initialize Kafka topic "user-events"
  And send message to event:
    """
    {
      "header": {
        "eventName": "user-updated",
        "trigger": ["eventtrigger", "API"]
      },
      "payload": {
        "myid": 12345,
        "myname": "User",
        "present": [{"mapid": 12, "mapname": "mapid12"}]
      }
    }
    """
  When build payload from JSON and publish to topic "user-events"
  Then validate the record in DB2 with query "SELECT * FROM USER_TABLE WHERE myid = 12345"
```

#### Send with Custom Headers
```gherkin
Scenario: Send JSON message with custom headers and validate DB2
  Given initialize Kafka topic "user-events"
  And send message to event:
    """
    {
      "header": {
        "eventName": "user-updated",
        "trigger": ["eventtrigger", "API"]
      },
      "payload": {
        "myid": 12345,
        "myname": "User",
        "present": [{"mapid": 12, "mapname": "mapid12"}]
      }
    }
    """
  When build payload from JSON and publish to topic "user-events" with headers
    | custom-header-1 | value1 |
    | custom-header-2 | value2 |
  Then validate the record in DB2 with query "SELECT * FROM USER_TABLE WHERE myid = 12345"
```

## Architecture

### Components

1. **KafkaPublisherService** (Service Layer): High-level service for publishing messages to Kafka
   - `initializeTopic(topicKey)`: Initializes connection to Kafka topic (creates topic if needed)
   - `buildAvroPayload(jsonString)`: Converts JSON to Avro GenericRecord
   - `buildAvroPayload(dataMap)`: Converts data map to Avro GenericRecord
   - `publishAvroMessage(topicKey, payload, headers)`: Publishes Avro message with headers
   - `publishJsonMessage(topicKey, jsonString, headers)`: Sends raw JSON message
   - `buildAndPublishAvroMessage(...)`: Convenience methods that combine build and publish operations

2. **KafkaProducerUtil** (Utility Layer): Low-level utility for Kafka operations
   - Handles actual Kafka producer creation and message sending
   - Manages topic initialization and producer lifecycle
   - Used internally by KafkaPublisherService

3. **AvroRecordBuilder**: Builds Avro records from data tables or JSON
   - Converts JSON strings to Avro GenericRecord
   - Converts data maps to Avro GenericRecord

4. **Db2Validator**: Validates data in DB2 database
   - Executes queries and validates results
   - Compares expected data with database records

5. **KafkaTopicConfig**: Manages topic configuration from application.yaml
   - Loads topic configurations
   - Provides default headers and topic settings

### Kafka Topic Configuration

Topics are configured in `application.yaml` under `spring.kafka.topics`. Each topic can have:
- `name`: Topic name
- `version`: Schema version
- `partitions`: Number of partitions
- `replication-factor`: Replication factor
- `default-headers`: Default Kafka headers applied to all messages

### Workflow

1. **Initialize Topic**: `Given initialize Kafka topic "user-events"`
   - Uses `KafkaPublisherService.initializeTopic()` to:
     - Connect to Kafka
     - Create topic if it doesn't exist
     - Set up producer for the topic

2. **Build Payload**: 
   - JSON is converted to Avro GenericRecord using `KafkaPublisherService.buildAvroPayload()`
   - Or use convenience method `buildAndPublishAvroMessage()` which combines build and publish

3. **Publish**: 
   - Message is published using `KafkaPublisherService.publishAvroMessage()` or `publishJsonMessage()`
   - Default headers from configuration are automatically applied
   - Additional custom headers (if provided) are merged with defaults
   - Proper serialization (Avro or JSON) is handled automatically

### Using the Service

The `KafkaPublisherService` is the recommended way to interact with Kafka in your tests:

```java
@Autowired
private KafkaPublisherService kafkaPublisherService;

// Initialize topic
kafkaPublisherService.initializeTopic("user-events");

// Build and publish Avro message from JSON
kafkaPublisherService.buildAndPublishAvroMessage("user-events", jsonString);

// Publish raw JSON
kafkaPublisherService.publishJsonMessage("user-events", jsonString);

// Publish with custom headers
Map<String, String> headers = new HashMap<>();
headers.put("custom-header", "value");
kafkaPublisherService.buildAndPublishAvroMessage("user-events", jsonString, headers);
```

### Avro Schema

The Avro schema is located at `src/test/resources/avro/schema/snapshot-event.avsc` and defines the structure for snapshot events with:
- Header (eventName, trigger)
- Payload (myid, myname, present mapids, classifications)

## Extending

To utilize functions from the main project:
1. The integration module already has access to main project classes via `implementation project(':')`
2. Import and use classes from the main project in step definitions or utility classes
3. Main project utilities can be autowired if they are Spring components

### Adding New Topics

Add topic configuration in `application.yaml`:

```yaml
spring:
  kafka:
    topics:
      your-topic-key:
        name: your-topic-name
        version: v1
        partitions: 3
        replication-factor: 1
        default-headers:
          message-type: "your-message-type"
          source: "integration-test"
```

Then use it in feature files:
```gherkin
Given initialize Kafka topic "your-topic-key"
When publish raw JSON message to topic "your-topic-key"
```

