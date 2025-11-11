# Integration Tests - BDD Framework

This module contains a BDD (Behavior-Driven Development) framework for integration testing using Cucumber, Java, and Gradle. The framework is completely isolated from the main application and uses `config.properties` for configuration instead of YAML files.

## Key Features

- **Complete Isolation**: Integration tests are completely isolated from the main application
- **No Spring Boot Dependencies**: Uses plain Java with JDBC and Kafka clients
- **Properties-based Configuration**: Uses `config.properties` instead of YAML files
- **BDD Testing**: Uses Cucumber for readable, maintainable test scenarios
- **Database Support**: Supports both PostgreSQL and DB2 databases
- **Kafka Integration**: Supports Avro message publishing with headers
- **No Docker Required**: Uses direct database and Kafka connections

## Project Structure

```
integration/
├── src/
│   └── test/
│       ├── java/
│       │   └── com/
│       │       └── example/
│       │           └── demo/
│       │               ├── db/
│       │               │   └── DatabaseReader.java          # Database utility for PostgreSQL and DB2
│       │               ├── kafka/
│       │               │   ├── KafkaAvroPublisher.java     # Kafka publisher for Avro messages
│       │               │   └── AvroRecordBuilder.java      # Avro record builder
│       │               ├── runners/
│       │               │   └── UserSyncEventsTestRunner.java  # Test runner
│       │               ├── steps/
│       │               │   ├── UserSyncEventsSteps.java    # Step definitions
│       │               │   └── Hooks.java                  # Cucumber hooks
│       │               └── utils/
│       │                   └── ConfigReader.java           # Configuration reader
│       └── resources/
│           ├── config.properties                           # Configuration file
│           ├── cucumber.properties                         # Cucumber configuration
│           ├── avro/
│           │   └── schema/
│           │       └── snapshot-event.avsc                 # Avro schema
│           └── features/
│               └── user-sync-events.feature                # BDD feature file
└── build.gradle                                            # Gradle build file
```

## Configuration

### config.properties

All configuration is stored in `integration/src/test/resources/config.properties`. Update this file with your database and Kafka connection details:

```properties
# PostgreSQL Configuration
postgres.url=jdbc:postgresql://localhost:5432/demo_db
postgres.username=postgres
postgres.password=postgres

# DB2 Configuration
db2.url=jdbc:db2://localhost:50000/MYDB2
db2.username=db2user
db2.password=db2pass

# Kafka Configuration
kafka.bootstrap.servers=localhost:9092
kafka.topic.user.sync.events=user-sync-events
kafka.schema.registry.url=http://localhost:8081
```

### Environment Variables

You can override configuration values using environment variables. The `ConfigReader` class checks environment variables before reading from the properties file. Environment variable names should be in UPPER_CASE with dots replaced by underscores:

- `POSTGRES_URL` instead of `postgres.url`
- `KAFKA_BOOTSTRAP_SERVERS` instead of `kafka.bootstrap.servers`

## Test Execution Flow

The test scenario follows this flow:

1. **Read from PostgreSQL**: Get account and segment ID from PostgreSQL
2. **Query Mapping Data**: Query PostgreSQL for additional mapping data
3. **Create Kafka Message**: Create Avro message with account data and headers
4. **Publish to Kafka**: Produce message to Kafka topic "user-sync-events"
5. **Wait for Processing**: Wait for the message to be processed by the application
6. **Query DB2**: Query DB2 to verify the account is mapped to segment
7. **Verification**: Verify that account is correctly mapped to segment in DB2

## Running Tests

### Run All Tests

```bash
cd integration
../gradlew test
```

### Run Specific Test

```bash
../gradlew test --tests "com.example.demo.runners.UserSyncEventsTestRunner"
```

### Run with Specific Tags

Update the feature file to include tags, then run:

```bash
../gradlew test --tests "com.example.demo.runners.UserSyncEventsTestRunner" -Dcucumber.filter.tags="@user-sync"
```

## Test Scenario

### Feature File: user-sync-events.feature

```gherkin
Feature: User Sync Events - Account to Segment Mapping

  Background:
    Given the test environment is configured

  @integration @kafka @db2 @postgres @user-sync
  Scenario: Verify account is mapped to segment after user sync event
    Given I read account and segment ID from PostgreSQL
    And I query PostgreSQL for mapping data for account "<account_id>"
    When I publish a Kafka Avro message to topic "user-sync-events" with account data and headers
    And I wait for the message to be processed
    Then I verify in DB2 that account is mapped to segment
      | user_id    | TEST_001 |
      | account_id | <account_id> |
      | segment_id | <segment_id> |
```

## Components

### ConfigReader

Utility class for reading configuration from `config.properties`. Supports:
- Reading string, integer, and boolean properties
- Environment variable overrides
- Default values

### DatabaseReader

Utility class for database operations:
- PostgreSQL queries
- DB2 queries
- Connection management
- Result set handling

### KafkaAvroPublisher

Utility class for publishing Avro messages to Kafka:
- Avro serialization
- Message headers
- Topic publishing
- Connection management

### AvroRecordBuilder

Utility class for building Avro records:
- Schema loading
- Record creation
- Type conversion
- Nested record handling

### UserSyncEventsSteps

Step definitions for BDD scenarios:
- Test setup and teardown
- Database queries
- Kafka message publishing
- Assertions and verification

## Database Schema Requirements

### PostgreSQL

The test expects the following tables:

1. **accounts** table with columns:
   - `account_id` (primary key)
   - `segment_id`
   - `status`

2. **account_segment_mapping** table with columns:
   - `account_id`
   - `map_id`
   - `map_name`
   - (other mapping columns as needed)

### DB2

The test expects the following table:

1. **target_users** table with columns:
   - `id` (primary key, e.g., TEST_001)
   - `account_id`
   - `segment_id`
   - (other columns as needed)

## Prerequisites

- Java 24
- Gradle
- PostgreSQL database (accessible)
- DB2 database (accessible)
- Kafka broker (running)
- Schema Registry (if using Confluent Avro serializer)

## Isolation from Main Application

The integration module is completely isolated from the main application:

1. **No Dependency**: Does not depend on the main application project
2. **No Spring Boot**: Does not use Spring Boot auto-configuration
3. **Separate Configuration**: Uses `config.properties` instead of `application.yml`
4. **Plain Java**: Uses plain Java with JDBC and Kafka clients
5. **Test-only Code**: All code is in `src/test` directory

## Troubleshooting

### Database Connection Issues

- Verify database URLs, usernames, and passwords in `config.properties`
- Check network connectivity to database servers
- Verify database drivers are in classpath

### Kafka Connection Issues

- Verify Kafka bootstrap servers in `config.properties`
- Check Kafka broker is running
- Verify Schema Registry URL if using Confluent serializer

### Test Failures

- Check logs for detailed error messages
- Verify database tables exist and have data
- Verify Kafka topic exists and is accessible
- Check Avro schema is correct

## Future Enhancements

- Support for multiple test scenarios
- Enhanced error handling and retry logic
- Test data setup and teardown utilities
- Performance testing capabilities
- Reporting enhancements
