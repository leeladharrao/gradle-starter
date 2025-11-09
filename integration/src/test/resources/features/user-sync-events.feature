Feature: User Sync Events End-to-End Processing

  As a system integrator
  I want to verify that user sync events flow correctly from PostgreSQL through Kafka to DB2
  So that I can ensure account-to-segment mapping is processed correctly

  Background:
    # Application consumer should be running and ready to process messages
    # The Spring Boot application will consume messages from Kafka topic "user-sync-events"

  @user-sync @e2e @integration
  Scenario: Complete user sync event flow with account to segment mapping
    # Step 1: Test reads from PostgreSQL to get account and/or segment ID
    Given I have account data in PostgreSQL with account ID "TEST_001"
    
    # Step 2 & 3: Test creates Kafka message with Avro GenericRecord and produces to topic
    When I create and produce an Avro GenericRecord message to user-sync-events topic
    
    # Step 4 & 5: Application consumer receives message (handled by app)
    # Step 6: Test waits for processing
    And I wait for the application to process the message
    
    # Step 7: Test queries PostgreSQL to get additional mapping data
    When I query PostgreSQL to get additional mapping data
    
    # Step 8: Test queries DB2
    And I query DB2 target_users table for ID "TEST_001"
    
    # Step 9: Verification
    Then I verify the DB2 record has id "TEST_001", name "Alice", email "alice@test.com"
    And I verify the account is mapped to segment
    And the status should be PASS

  @user-sync @e2e @integration
  Scenario: User sync event with custom wait time
    Given I have account data in PostgreSQL with account ID "TEST_002"
    When I create and produce an Avro GenericRecord message to user-sync-events topic
    And I wait 2 to 5 seconds for processing
    When I query PostgreSQL to get additional mapping data for account "TEST_002"
    And I query DB2 target_users table for ID "TEST_002"
    Then I verify the data in DB2 matches the expected mapping
    And the status should be PASS

  @user-sync @e2e @integration
  Scenario: User sync event with account or segment ID
    Given I have account or segment data in PostgreSQL with ID "TEST_003"
    When I create and produce an Avro GenericRecord message to Kafka topic "user-sync-events"
    And I wait for the application to process the message
    When I query PostgreSQL to get additional mapping data
    And I query DB2 target_users table
    Then I verify the account is mapped to segment
    And the status should be PASS

