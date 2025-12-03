# Integration Test Framework - Flow Documentation

## Overview
Your integration test framework supports **profile-based testing** where the same feature files run against either mock or real infrastructure.

---

## File Structure

```
integration/
├── src/test/java/com/example/demo/
│   ├── config/
│   │   ├── MockInfrastructureConfiguration.java      [@Profile("mock")]
│   │   ├── IntegrationInfrastructureConfiguration.java [@Profile("integration")]
│   │   └── KafkaTestConfiguration.java               [@Profile({"mock", "integration"})]
│   ├── runner/
│   │   ├── CucumberConfiguration.java                [Loads DemoApplication + configs]
│   │   └── CucumberTestRunner.java                   [Scans features, glue: com.example.demo]
│   ├── connectors/impl/
│   │   ├── PostgresConnector.java                    [Uses @Qualifier("postgresJdbcTemplate")]
│   │   ├── Database2Connector.java                   [Uses @Qualifier("db2JdbcTemplate")]
│   │   └── KafkaConnector.java                       [Uses KafkaTemplate]
│   └── stepdef/                                      [Your step definitions]
└── src/test/resources/
    ├── application-mock.yml                          [H2 datasource configs]
    ├── application-integration.yml                   [Real Postgres/DB2 configs]
    ├── schema-postgres.sql                           [H2 schema for Postgres mock]
    ├── schema-db2.sql                                [H2 schema for DB2 mock]
    └── features/                                     [Your .feature files]
```

---

## Execution Flow

### 1. Test Command
```bash
# Mock mode
./gradlew :integration:test -Dspring.profiles.active=mock

# Integration mode
./gradlew :integration:test -Dspring.profiles.active=integration
```

### 2. Cucumber Initialization
```
CucumberTestRunner
    ↓
Scans: src/test/resources/features/*.feature
Glue:  com.example.demo (finds all step definitions)
    ↓
CucumberConfiguration (@CucumberContextConfiguration)
```

### 3. Spring Context Loading
```
@SpringBootTest(classes = {
    DemoApplication.class,                    // Your main application
    MockInfrastructureConfiguration.class,    // Active if profile=mock
    IntegrationInfrastructureConfiguration.class  // Active if profile=integration
})
```

### 4. Profile-Based Bean Creation

#### When `-Dspring.profiles.active=mock`:

**MockInfrastructureConfiguration** creates:
```java
@Bean postgresDataSource()
  → Creates: jdbc:h2:mem:postgres
  → Executes: schema-postgres.sql
  → Tables: segments, offer_segment_mapping

@Bean db2DataSource()
  → Creates: jdbc:h2:mem:db2 (DB2 mode)
  → Executes: schema-db2.sql
  → Tables: offers

@Bean postgresJdbcTemplate()
  → Points to: H2 postgres datasource

@Bean db2JdbcTemplate()
  → Points to: H2 db2 datasource

@Bean embeddedKafkaBroker()
  → Creates: In-memory Kafka broker
```

**KafkaTestConfiguration** creates:
```java
@Bean kafkaTemplate()
  → bootstrap-servers: ${spring.embedded.kafka.brokers}
  → Points to: Embedded Kafka
```

#### When `-Dspring.profiles.active=integration`:

**IntegrationInfrastructureConfiguration** creates:
```java
@Bean postgresDataSource()
  → Connects to: jdbc:postgresql://localhost:5432/demo_db

@Bean db2DataSource()
  → Connects to: jdbc:db2://localhost:50000/demo_db

@Bean postgresJdbcTemplate()
  → Points to: Real Postgres

@Bean db2JdbcTemplate()
  → Points to: Real DB2
```

**KafkaTestConfiguration** creates:
```java
@Bean kafkaTemplate()
  → bootstrap-servers: localhost:9092
  → Points to: Real Kafka
```

### 5. Your Application Starts
```
DemoApplication.main()
    ↓
Kafka consumers start listening
    ↓
Ready to process events
```

### 6. Feature File Execution

Example feature:
```gherkin
Scenario: Customer receives offer
  Given customer 12345 exists in Postgres
  When customer event is published
  Then customer is enrolled in offer in DB2
```

**Execution:**
```
Step: Given customer 12345 exists in Postgres
    ↓
DatabaseStepDef.customerExistsInPostgres()
    ↓
@Autowired PostgresConnector
    ↓
Uses: postgresJdbcTemplate (points to H2 or real Postgres based on profile)
    ↓
Inserts test data

Step: When customer event is published
    ↓
SnapshotEventStepDef.publishEvent()
    ↓
@Autowired KafkaConnector
    ↓
Uses: kafkaTemplate (points to Embedded or real Kafka based on profile)
    ↓
Publishes event

[Your DemoApplication Kafka consumer receives event]
    ↓
Processes event
    ↓
Fetches from Postgres (via postgresJdbcTemplate)
    ↓
Updates DB2 (via db2JdbcTemplate)

Step: Then customer is enrolled in offer in DB2
    ↓
OfferStepDef.verifyEnrollment()
    ↓
@Autowired Database2Connector
    ↓
Uses: db2JdbcTemplate (points to H2 or real DB2 based on profile)
    ↓
Queries and verifies data
```

---

## Key Points

### What Makes This Work:

1. **Profile-based infrastructure**
   - `@Profile("mock")` → MockInfrastructureConfiguration
   - `@Profile("integration")` → IntegrationInfrastructureConfiguration

2. **Automatic H2 schema initialization**
   - `schema-postgres.sql` executed when `postgresDataSource` bean is created
   - `schema-db2.sql` executed when `db2DataSource` bean is created

3. **Same bean names for both profiles**
   - `postgresJdbcTemplate` exists in both configs
   - `db2JdbcTemplate` exists in both configs
   - Your connectors use `@Qualifier` to inject them

4. **Your application runs during tests**
   - `DemoApplication` is loaded by Spring
   - Kafka consumers are active
   - Events are processed in real-time

5. **Same feature files work for both profiles**
   - No code changes needed
   - Just switch `-Dspring.profiles.active`

---

## Running Your Tests

### Quick Start
```bash
# Run all tests with mock infrastructure
./gradlew :integration:test -Dspring.profiles.active=mock

# Run specific feature with mock
./gradlew :integration:test -Dspring.profiles.active=mock \
  -Dcucumber.filter.tags="@YourTag"

# Run with real infrastructure (requires Postgres, DB2, Kafka running)
./gradlew :integration:test -Dspring.profiles.active=integration
```

### What You'll See
- Cucumber finds your feature files
- Spring starts your DemoApplication
- H2 databases are created and initialized (mock mode)
- Embedded Kafka starts (mock mode)
- Your step definitions execute
- Your application processes events
- Tests verify results
- Everything cleans up automatically

---

## Summary

Your integration test framework provides:
- ✅ Profile-based infrastructure switching
- ✅ Automatic H2 schema initialization
- ✅ Your application running during tests
- ✅ Same feature files for mock and integration
- ✅ Proper bean naming and injection
- ✅ Clean separation of concerns
