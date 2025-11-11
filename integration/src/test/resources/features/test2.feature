Feature: User Sync Event Processing
  As a system
  I want to consume user sync events from Kafka
  So that user data is synchronized between PostgreSQL and DB2

  @database @kafka @smoke
  Scenario: Successfully sync single user data from PostgreSQL to DB2
#    Given I have a user account with id "TEST_001" in PostgreSQL
#    And the user belongs to segment "PREMIUM"
    When I verify the user data exists in PostgreSQL
    And I retrieve segment mapping for user "TEST_001"
    And I create a Kafka message with the user data
    And I produce the message to topic "user-sync-events"
    And I wait for the application to process the message
    Then I should find the user in DB2 target_users table
    And the user data in DB2 should match the source data
    And the segment mapping should be correctly applied
    And the user field "segment" should be "PREMIUM"

  @database @kafka
  Scenario: Sync multiple users in batch
    Given I have the following users in PostgreSQL
      | id      | segment |
      | TEST_002 | BASIC   |
      | TEST_003 | PREMIUM |
      | TEST_004 | STANDARD |
    When I create Kafka messages for all users
    And I produce all messages to topic "user-sync-events"
    And I wait for the application to process all messages
    Then all users should be present in DB2 target_users table
    And all users should have correct segment mappings
    And I should have 3 users in DB2

  @database @kafka @validation
  Scenario: Verify data transformation during sync
    Given I have a user account with id "TEST_005" in PostgreSQL
    And the user belongs to segment "PREMIUM"
    When I create a Kafka message with the user data
    And I produce the message to topic "user-sync-events"
    And I wait for the application to process the message
    Then I should find the user in DB2 target_users table
    And the transformed data should contain calculated fields
    And I log the DB2 user data
    And I log the PostgreSQL user data

  @database @kafka @stress
  Scenario: Sync with different segment types
    Given I have the following users in PostgreSQL
      | id      | segment |
      | TEST_006 | PREMIUM |
      | TEST_007 | BASIC   |
      | TEST_008 | STANDARD |
    When I create Kafka messages for all users
    And I produce all messages to topic "user-sync-events"
    And I wait for the application to process all messages
    Then all users should be present in DB2 target_users table
    And the user field "id" should be "TEST_006"
    And all users should have correct segment mappings