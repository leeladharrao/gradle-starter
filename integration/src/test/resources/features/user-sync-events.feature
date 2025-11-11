Feature: User Sync Events - Account to Segment Mapping

  This feature verifies that when a Kafka event is published to user-sync-events topic,
  the account is correctly mapped to a segment in the target system (DB2).

  Background:
    Given the test environment is configured

  @integration @kafka @db2 @postgres @user-sync
  Scenario: Verify account is mapped to segment after user sync event
    # Step 1: Test reads from PostgreSQL: get account and or segment id
    Given I read account and segment ID from PostgreSQL
    
    # Step 2: Test queries postgres table to get additional correct mapping data
    And I query PostgreSQL for mapping data for account "<account_id>"
    
    # Step 3: Test creates Kafka message with this data + headers (generic record and avro)
    # Step 4: Produces to Kafka topic "user-sync-events"
    When I publish a Kafka Avro message to topic "user-sync-events" with account data and headers
    
    # Step 5: Test queries DB2: "Select from target_users where id=TEST_001"
    And I wait for the message to be processed
    
    # Step 6: Verification - Expected: account is mapped to segment
    Then I verify in DB2 that account is mapped to segment
      | user_id    | TEST_001 |
      | account_id | <account_id> |
      | segment_id | <segment_id> |

