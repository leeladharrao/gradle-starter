# Integration Tests Module

This module contains BDD functional test cases using Cucumber for testing Kafka event publishing and DB2 data validation.

## Key Features

- **Complete Isolation**: Integration tests are completely isolated from the main application
- **Spring Boot Compatible**: Uses Spring Boot test configuration without interfering with main app
- **Kafka Integration**: Supports Avro message publishing with headers
- **DB2 Validation**: Validates database records after message processing
- **BDD Testing**: Uses Cucumber for readable, maintainable test scenarios

## Architecture

### Isolation Strategy

The integration module is completely isolated from the main application:

1. **Separate Configuration**: Uses `IntegrationTestConfig` instead of main `DemoApplication`
2. **Test Profile**: Uses `integration` profile with `application-integration.yml`
3. **No Web Environment**: Tests run without web server (`WebEnvironment.NONE`)
4. **Separate Component Scan**: Only scans test-specific packages

### Components

1. **KafkaPublisherService**: High-level service for publishing messages
   - `initializeTopic(topicKey)`: Initialize Kafka topic
   - `buildAvroPayload(dataMap)`: Build Avro records from data
   - `publishAvroMessage(...)`: Publish Avro messages with headers
   - `buildAndPublishAvroMessage(...)`: Convenience methods

2. **KafkaTestPublisher**: Low-level Kafka publisher utility
   - Handles actual Kafka producer operations
   - Manages message serialization

3. **Db2Helper**: Database validation utility
   - `validateQuery(query, expectedData)`: Validate DB2 records
   - `waitForAccountLink(...)`: Poll for account linkage

4. **AvroRecordBuilder**: Builds Avro records from schemas

## Setup

### Prerequisites

- Java 24
- Kafka broker running (default: localhost:9092)
- Schema Registry (if using Confluent serializer, default: localhost:8081)
- DB2 database accessible
- PostgreSQL database (if needed)

### Configuration

Update `src/test/resources/application-integration.yml`:

```yaml
spring:
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}
    producer:
      value-serializer: io.confluent.kafka.serializers.KafkaAvroSerializer
    properties:
      schema.registry.url: ${SCHEMA_REGISTRY_URL:http://localhost:8081}

  datasource:
    db2:
      url: ${DB2_JDBC_URL:jdbc:db2://localhost:50000/MYDB2}
      username: ${DB2_USERNAME:db2user}
      password: ${DB2_PASSWORD:db2pass}

integration:
  kafka-topic: ${KAFKA_TOPIC:user-events}
  timeout-seconds: ${INTEGRATION_TIMEOUT_SECONDS:180}
```

### Environment Variables

- `KAFKA_BOOTSTRAP_SERVERS`: Kafka broker address
- `SCHEMA_REGISTRY_URL`: Schema Registry URL
- `DB2_JDBC_URL`: DB2 connection URL
- `DB2_USERNAME`: DB2 username
- `DB2_PASSWORD`: DB2 password
- `KAFKA_TOPIC`: Kafka topic name

## Running Tests

```bash
cd integration
../gradlew test
```

Or run specific feature:

```bash
../gradlew test --tests "com.example.demo.runners.TestRunner"
```

## Feature Files

### kafka-db2-validation.feature

Basic scenario for sending Kafka messages and validating DB2:

```gherkin
Feature: Send Kafka event and validate DB2 data

  @integration @kafka @db2 @avro
  Scenario: Send dynamic Avro or JSON message and verify DB2 record
    Given a Kafka message with dynamic values
      | eventName | user-updated |
      | myid      | 12345        |
      | myname    | User         |
    When the message is sent to Kafka topic "user-events"
    Then validate the record in DB2 with query "SELECT * FROM USER_TABLE WHERE myid = 12345"
```

### kafka-json-validation.feature

Scenarios for JSON message handling (when implemented).

## Avro Schema

The Avro schema is located at `src/test/resources/avro/schema/snapshot-event.avsc`.

It defines:
- Header (eventName, trigger)
- Payload (myid, myname, present segments, classifications)

## Extending

### Adding New Topics

Update `application-integration.yml`:

```yaml
integration:
  kafka-topic: your-topic-name
```

### Using Main Application Classes

The integration module has access to main application classes via:
```gradle
implementation project(':')
```

However, to maintain isolation, prefer creating test-specific utilities.

### Adding New Step Definitions

1. Create step definition class in `com.example.demo.steps`
2. Annotate with `@SpringBootTest` (inherited from `CucumberSpringContextConfig`)
3. Use `@Autowired` to inject services

## Troubleshooting

### Schema Not Found

Ensure `avro/schema/snapshot-event.avsc` exists in `src/test/resources`.

### Kafka Connection Issues

Check:
- Kafka broker is running
- `KAFKA_BOOTSTRAP_SERVERS` is correct
- Network connectivity

### DB2 Connection Issues

Check:
- DB2 is accessible
- Credentials in `application-integration.yml` are correct
- JDBC driver is in classpath

### Spring Context Issues

Ensure:
- `CucumberSpringContextConfig` is in the glue code
- Test profile `integration` is active
- No conflicting bean definitions

## Best Practices

1. **Isolation**: Never import main application configuration classes
2. **Profiles**: Always use `integration` profile for tests
3. **Configuration**: Use environment variables for sensitive data
4. **Logging**: Use appropriate log levels (DEBUG for troubleshooting)
5. **Cleanup**: Ensure proper resource cleanup in hooks

