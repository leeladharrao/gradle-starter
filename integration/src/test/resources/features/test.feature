Feature: Account TTPID Sync from PostgreSQL through Kafka to DB2
  As an integration test
  I want to verify that account TTPID is generated and synced to DB2
  So that the account enrichment pipeline works end-to-end

  Background: Setup test environment
    Given PostgreSQL database is ready
    And DB2 database is ready
    And Kafka broker is available on "localhost:9092"
    And a unique test batch ID is generated

  @smoke @critical
  Scenario: Successfully generate and sync TTPID to DB2 for an account
    # Setup - Create test account in PostgreSQL
    Given I have an account in PostgreSQL with:
      | Field         | Value                   |
      | targetid      | 1                       |
      | targetname    | leela                   |
      | segment_id    | 12                      |
      | segment_name  | segment12               |

    # Phase 1: Query PostgreSQL for initial account state
    When I query PostgreSQL for account details with account_id "TEST_ACC_001"
    Then I should get account with:
      | Field         | Value                   |
      | targetname    | leela                   |
      | segment_id    | 12                      |
      | segment_name  | segment12               |
      | ttpid         | null                    |

    # Phase 2: Create and produce Kafka message
    When I create an AccountEvent Kafka message with:
      | Field         | Value                   |
      | targetid      | 1                       |
      | targetname    | leela                   |
    And I add Kafka headers:
      | Header Name    | Header Value            |
      | event-type     | ACCOUNT_ENRICHMENT      |
      | correlation-id | corr-test-001           |
    And I produce the Kafka message to topic "account-events"
    Then the message was successfully produced

    # Phase 3: Wait for application processing
    When I wait up to 30 seconds for the application to process the event

    # Phase 4: Query PostgreSQL again for TTPID
    And I query PostgreSQL for account details with account_id "TEST_ACC_001" again
    Then the account should have a generated TTPID
    And the TTPID should follow the pattern "TTP_[A-Z0-9]{8}"

    # Phase 5: Query DB2 for verification
    When I query DB2 for account with account_id "TEST_ACC_001"
    Then the DB2 record should exist with:
      | Field         | Value                   |
      | targetid      | 1                       |
      | targetname    | leela                   |
      | ttpid         | <generated_ttpid>       |
    And the DB2 record should have batch_id matching the test batch
    And the record should have been updated within the last 10 seconds

    # Phase 6: Cross-verify data
    When I compare the PostgreSQL and DB2 records
    Then the TTPID in DB2 record should match the PostgreSQL value
    And the records should match

    # Phase 7: Cleanup
    When I delete the test account from PostgreSQL
    And I delete the test account from DB2
    Then the account does not exist in PostgreSQL
    And the test should complete successfully

  @integration @e2e
  Scenario: Account with multiple segments sync correctly
    # Setup - Create account with multiple segments
    Given I create a test account with:
      | field      | value      |
      | targetid   | 2          |
      | targetname | bender     |

    # Insert into PostgreSQL with multiple segments
    When I insert the account into PostgreSQL

    # Create Kafka message with multiple segments
    And I create an AccountEvent Kafka message with:
      | Field      | Value  |
      | targetid   | 2      |
      | targetname | bender |

    And I add Kafka headers:
      | Header Name    | Header Value            |
      | event-type     | ACCOUNT_ENRICHMENT      |
      | correlation-id | corr-test-002           |

    # Produce to Kafka
    And I produce the Kafka message to topic "account-events"
    Then the message was successfully produced

    # Wait for processing
    When I wait up to 30 seconds for the account to be synced with TTPID

    # Verify in DB2
    Then I query DB2 for account with account_id "TEST_ACC_002"
    And the DB2 record should exist with:
      | Field         | Value   |
      | targetid      | 2       |
      | targetname    | bender  |

    # Verify TTPID generated
    And the account should have a generated TTPID
    And I verify the TTPID format is valid

    # Cleanup
    When I delete the test account from PostgreSQL
    And I delete the test account from DB2
    Then the test should complete successfully

  @processing
  Scenario: Verify async processing completes within timeout
    # Setup account
    Given I have an account in PostgreSQL with:
      | Field         | Value      |
      | targetid      | 3          |
      | targetname    | fry        |
      | segment_id    | 15         |
      | segment_name  | segment15  |

    # Store start time
    When I print the test context

    # Create and produce message
    And I create an AccountEvent Kafka message with:
      | Field      | Value |
      | targetid   | 3     |
      | targetname | fry   |

    And I add Kafka headers:
      | Header Name    | Header Value    |
      | event-type     | ACCOUNT_ENRICHMENT |
      | correlation-id | corr-test-003   |

    And I produce the Kafka message to topic "account-events"

    # Wait for processing
    When I wait up to 30 seconds for the application to process the event

    # Verify timing
    Then the processing should complete within 35 seconds

    # Verify results
    When I query DB2 for account with account_id "TEST_ACC_003"
    Then the DB2 record should exist with:
      | Field      | Value |
      | targetid   | 3     |
      | targetname | fry   |

    # Cleanup
    When I delete the test account from PostgreSQL
    And I delete the test account from DB2
    Then the test should complete successfully

  @validation @error-handling
  Scenario: Verify TTPID format validation
    # Setup account
    Given I have an account in PostgreSQL with:
      | Field         | Value      |
      | targetid      | 4          |
      | targetname    | amy        |
      | segment_id    | 20         |
      | segment_name  | segment20  |

    # Query PostgreSQL
    When I query PostgreSQL for account details with account_id "TEST_ACC_004"
    Then I should get account with:
      | Field      | Value |
      | targetname | amy   |
      | ttpid      | null  |

    # Create and produce message
    When I create an AccountEvent Kafka message with:
      | Field      | Value |
      | targetid   | 4     |
      | targetname | amy   |

    And I add Kafka headers:
      | Header Name    | Header Value            |
      | event-type     | ACCOUNT_ENRICHMENT      |
      | correlation-id | corr-test-004           |

    And I produce the Kafka message to topic "account-events"

    # Wait for sync with TTPID
    When I wait up to 30 seconds for the account to be synced with TTPID

    # Verify TTPID format
    Then I query DB2 for account with account_id "TEST_ACC_004"
    And the account should have a generated TTPID
    And I verify the TTPID format is valid
    And the TTPID should follow the pattern "TTP_[A-Z0-9]{8}"

    # Cleanup
    When I delete the test account from PostgreSQL
    And I delete the test account from DB2
    Then the test should complete successfully

  @data-integrity
  Scenario: Verify all account segments are correctly synced
    # Setup account with multiple segments
    Given I create a test account with:
      | field      | value      |
      | targetid   | 5          |
      | targetname | professor  |

    When I insert the account into PostgreSQL

    # Create Kafka message
    And I create an AccountEvent Kafka message with:
      | Field      | Value      |
      | targetid   | 5          |
      | targetname | professor  |

    And I add Kafka headers:
      | Header Name    | Header Value            |
      | event-type     | ACCOUNT_ENRICHMENT      |
      | correlation-id | corr-test-005           |

    # Produce message
    And I produce the Kafka message to topic "account-events"

    # Wait for sync
    When I wait up to 30 seconds for the account to be synced with TTPID

    # Verify in DB2
    Then I query DB2 for account with account_id "TEST_ACC_005"
    And the DB2 record should exist with:
      | Field         | Value      |
      | targetid      | 5          |
      | targetname    | professor  |

    # Verify data integrity
    When I compare the PostgreSQL and DB2 records
    Then the records should match

    # Cleanup
    When I delete the test account from PostgreSQL
    And I delete the test account from DB2
    Then the test should complete successfully

  @cleanup @data-reset
  Scenario: Verify test data cleanup works correctly
    # Create test account
    Given I have an account in PostgreSQL with:
      | Field         | Value         |
      | targetid      | 6             |
      | targetname    | zoidberg      |
      | segment_id    | 25            |
      | segment_name  | segment25     |

    # Verify account exists
    Then the account exists in PostgreSQL

    # Cleanup
    When I delete the test account from PostgreSQL

    # Verify cleanup
    Then the account does not exist in PostgreSQL
    And the test should complete successfully

  @smoke @minimal
  Scenario: Minimal test - account to DB2 sync
    # Setup
    Given I have an account in PostgreSQL with:
      | Field         | Value       |
      | targetid      | 7           |
      | targetname    | hermes      |
      | segment_id    | 30          |
      | segment_name  | segment30   |

    # Create and produce message
    When I create an AccountEvent Kafka message with:
      | Field      | Value   |
      | targetid   | 7       |
      | targetname | hermes  |

    And I add Kafka headers:
      | Header Name    | Header Value            |
      | event-type     | ACCOUNT_ENRICHMENT      |
      | correlation-id | corr-test-007           |

    And I produce the Kafka message to topic "account-events"

    # Wait and verify
    When I wait up to 30 seconds for the application to process the event

    Then I query DB2 for account with account_id "TEST_ACC_007"
    And the DB2 record should exist with:
      | Field         | Value   |
      | targetid      | 7       |
      | targetname    | hermes  |

    # Cleanup
    When I delete the test account from PostgreSQL
    And I delete the test account from DB2
    Then the test should complete successfully