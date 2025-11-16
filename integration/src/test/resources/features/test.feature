Feature: Account Single Segment Enrollment
  As a test automation engineer
  I want to verify single segment enrollment for accounts
  So that offer enrollment is correctly handled

  Scenario: Single segment enrollment for account
    Given I have an account with targetId 1 and customerId 100
    And I have a snapshot event for account from file "account_enrollment_events.json"
    And the offer-segment mappings are loaded from "offer_mappings.json"
    When I publish the account snapshot event to Kafka topic "application-name.account.events"
    And I wait for offers to be processed and available in DB2
    And I query current segments from Postgres for the target
    And I query current enrolled offers from DB2 for the target
    And I calculate expected offers based on classifications for account
    Then the calculated offers should match actual DB2 enrolled offers
    And offers in enrolled classifications should be enrolled in DB2



Feature: Account Single Segment Enrollment
  As a business stakeholder
  I want accounts to be enrolled into the correct offer segments
  So that customers receive the right offers based on their classifications

  A "BA" with id 123456 needs to be enrolled into "12|13|14" segments
  - I query current enrolled offers from DB2 for the target
  - I query current segments from Postgres for the target
  A segmentation event is published to Kafka topic "application-name.account.events"
  - And I query current enrolled offers from DB2 for the target
  - I calculate expected offers based on classifications for account
  - the calculated offers should match actual DB2 enrolled offers

  Scenario: Successful enrollment of an account into a single offer segment
    Given an account exists with a specific target and customer identifier
    And the account has a valid snapshot of its latest state
    And the system has predefined offer-to-segment classification rules
    When the account snapshot is processed by the enrollment system
    Then the system should determine the correct offer segment for the account
    And the system should enroll the account into the appropriate offer(s)
    And the enrolled offers should be stored in the central offers database
    And the enrolled offers should match what is expected from the business classification rules



Feature: Business Account Segment Enrollment Validation
  The system must correctly enroll a Business Account (BA) into its eligible offer segments
  based on defined business classification and segmentation rules.

  Scenario: Enrollment of BA 123456 into segments 12, 13, and 14
    Given a Business Account with identifier "123456" exists
    And the account's current enrolled offers are retrieved from the enterprise offers database
    And the account's current segment classifications are retrieved from the customer segmentation repository
    When a new segmentation event for the account is submitted to the enterprise event processing platform
    And the updated enrolled offers for the account are retrieved from the enterprise offers database
    And the system determines the expected eligible offers for the account based on business classification rules
    Then the actual enrolled offers recorded in the enterprise offers database should match the expected eligible offers



# features/account/ba_segment_enrollment_scenario.feature
Feature: BA Enrollment into Multiple Segments
  As an integration test
  I want to verify the application name application correctly enrolls BAs into offers based on segment classifications
  So that the offer enrollment state in DB2 matches the calculated expected state

  Scenario: BA 123456 is enrolled into segments 12, 13, and 14
    Given a BA with id 123456 needs to be enrolled into segments 12, 13, 14
    And existing offers are captured from DB2 for BA 123456
#    And offer-segment mappings are loaded from Postgres

    When a segmentation snapshot event for BA 123456 with enrolled segments 12, 13, 14 is published to Kafka topic "application-name.account.events"
    And wait for the application name application to process the snapshot event
    And the application fetches existing offers from DB2 for BA 123456
    And the application fetches offer-segment mappings from Postgres
    And the application calculates enrolled and unenrolled offers based on segment classifications
    And the application updates the new offer enrollment state to DB2
    And wait for DB2 to be updated with the new offer state

    Then query current enrolled offers from DB2 for BA 123456
    And calculate expected offers based on enrolled segments 12, 13, 14 and their mappings
    Then the calculated offers should match the actual offers in DB2
    And all offers mapped to segments 12, 13, 14 should be enrolled in DB2 for BA 123456





Feature: BA Enrollment into Multiple Segments
  As an integration test engineer
  I want to validate that the application name application correctly enrolls Business Accounts (BAs)
  into eligible offers based on their segment classifications
  So that the final offer enrollment state stored in the enterprise system is accurate

  Scenario: BA 123456 is enrolled into segments 12, 13, and 14

    # BUSINESS: Define the account and intended segments
    # TECH/INTEGRATION: You can load BA profile, validate baseline data, ensure DB2/Postgres have initial state
    Given a "BA" with id "123456" is expected to be classified into segments "12,13,14"

    # BUSINESS: Capture initial system state before changes
    # TECH/INTEGRATION: Query DB2 for existing offers, ensure the application starts from a known predictable state
    And the current enrolled offers for BA are retrieved from the DB2 database

    # BUSINESS: A new segmentation update is triggered for the BA
    # TECH/INTEGRATION: Publish Kafka segmentation event, validate message format, headers, schema, traceability
    When a segmentation event for BA "123456" reflecting segments 12, 13, and 14 is processed by the system

    # BUSINESS: Wait for the system to apply business logic and update state
    # TECH/INTEGRATION: Wait for event consumption, async processing, retry mechanisms, logs, processing success outcomes
    And the application completes processing of the segmentation update

    # BUSINESS: The system updates the BA's offer enrollments based on business classification rules
    # TECH/INTEGRATION: Validate DB2 updates, verify Postgres segment-to-offer mapping retrieval, transformation logic
    And the system determines the new set of eligible offers based on the BA's updated segment classifications

    # BUSINESS: The system writes the calculated offer enrollments into the central offer repository
    # TECH/INTEGRATION: Validate write operations, DB2 commits, versioning, audit tables, downstream effects
    And the new offer enrollment state for BA "123456" is written to the enterprise offers database

    # BUSINESS: After processing, the final offer enrollment state must reflect business rules
    # TECH/INTEGRATION: Query DB2 and compare actual values vs expected values
    Then the currently enrolled offers for BA "123456" should be retrieved from the enterprise offers database

    # BUSINESS: Expected offers must match the classification rules for segments 12, 13, and 14
    # TECH/INTEGRATION: Cross-check logic: classification rules → offer mapping → expected enrollments
    And the expected eligible offers should be calculated based on the BA's enrolled segments and business mapping rules

    # BUSINESS: Final verification ensuring business correctness
    # TECH/INTEGRATION: Assert exact match, no missing offers, no extra offers, validate state consistency
    Then the actual offers recorded for BA "123456" should match the expected eligible offers

    # BUSINESS: All offers related to segments must be properly enrolled
    # TECH/INTEGRATION: Validate segment coverage, mapping completeness, corner cases (partial segments, duplicates)
    And all offers mapped to segments 12, 13, and 14 must be enrolled for BA "123456"




    Given a "BA" with id 123456 is expected to be classified into segments "12,13,14"
    And the current enrolled offers for BA are retrieved from the DB2 database

    When A segmentation event for "BA" is published to Kafka topic
    # BUSINESS: Wait for the system to apply business logic and update state
    # TECH/INTEGRATION: Wait for event consumption, async processing, retry mechanisms, logs, processing success outcomes
    And the application consumes the message and processes the updated classifications
    # BUSINESS: The system updates the BA's offer enrollments based on business classification rules
    # TECH/INTEGRATION: Validate DB2 updates, verify Postgres segment-to-offer mapping retrieval, transformation logic
    And the application determines the new set of eligible offers based on the updated segment classifications
    # BUSINESS: The system writes the calculated offer enrollments into the central offer repository
    # TECH/INTEGRATION: Validate write operations, DB2 commits, versioning, audit tables, downstream effects
    And the new offer enrollment state for BA is written to the DB2 database
    # BUSINESS: After processing, the final offer enrollment state must reflect business rules
    # TECH/INTEGRATION: Query DB2 and compare actual values vs expected values
    Then the currently enrolled offers for BA should be retrieved from the DB2 database
    # BUSINESS: Expected offers must match the classification rules for segments 12, 13, and 14
    # TECH/INTEGRATION: Cross-check logic: classification rules → offer mapping → expected enrollments
    And the expected eligible offers should be calculated based on the enrolled segments
    # BUSINESS: Final verification ensuring business correctness
    # TECH/INTEGRATION: Assert exact match, no missing offers, no extra offers, validate state consistency
    Then the actual offers recorded for BA should match the expected eligible offers
    # BUSINESS: All offers related to segments must be properly enrolled
    # TECH/INTEGRATION: Validate segment coverage, mapping completeness, corner cases (partial segments, duplicates)
    And all offers mapped to segments 12, 13, and 14 must be enrolled for BA "123456"

# features/account/ba_enrollment_scenario.feature
Feature: BA Enrollment Based on Segment Classification
  As an integration test
  I want to verify that the application name application correctly enrolls BAs into offers
  So that the offer state in DB2 reflects the segment classifications using the segment-to-offer mappings from Postgres

  Scenario: BA 123456 is enrolled into offers based on segment classifications 12, 13, 14
    Given BA with id 123456 is expected to be classified into segments 12, 13, and 14
    And the current enrolled offers for BA 123456 are retrieved from DB2

    When a segmentation snapshot event for BA is published to Kafka topic
    And the application consumes and processes the segmentation event
    And the application retrieves the segment-to-offer mappings from the Postgres table
    And the application determines the new set of eligible offers based on the updated segment classifications
    And the application enrolls the calculated offers and updates them in DB2

    Then the currently enrolled offers for BA are retrieved from DB2
    And the expected eligible offers are calculated based on the previous exisitng offers and the classified segments
    Then the actual enrolled offers recorded in DB2 match the expected eligible offers
    And all offers that correspond to segments in the Postgres mapping table must be enrolled in DB2

