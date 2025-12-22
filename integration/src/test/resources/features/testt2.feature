# features/account/ba_enrollment_scenario.feature
Feature: BA Enrollment Based on Segment Classification
  As an integration test
  I want to verify that the application name application correctly enrolls BAs into offers
  So that the offer state in DB2 reflects the segment classifications using the segment-to-offer mappings from Postgres

  Scenario Outline: BA <ba_id> is enrolled into offers based on segment classifications <segments>
    Given BA with id <ba_id> has an existing offer <existing_offer_id>
    When additional segments <segments> are classified
    Then the existing offer should be unenrolled
    And the new offer <new_offer_id> should be enrolled

    Examples:
      | ba_id  | existing_offer_id | segments   | new_offer_id |
      | 123456 | 1324              | 12, 13, 14 | 9001         |
      | 987654 | 5555              | 8, 9       | 9002         |
      | 456789 | 1000              | 1, 2, 3    | 9003         |
      | 999999 | 1001, 1002        | 40, 41     | 8001, 8002   |

  Scenario Outline: BA <ba_id> has existing offer unenrolled when segment combination does not match any offer
    Given BA with id <ba_id> has an existing offer <existing_offer_id>
    When additional segments <segments> are classified
    Then the existing offer should be unenrolled
    And no new offer should be enrolled

    Examples:
      | ba_id  | existing_offer_id | segments |
      | 111111 | 2000              | 99, 100  |
      | 222222 | 3000              | 50       |
      | 333333 | 4000              | 77, 88   |

  Scenario Outline: BA <ba_id> retains existing offer and invalid offer <invalid_offer_id> is not enrolled
    Given BA with id <ba_id> has an existing offer <existing_offer_id>
    When additional segments <segments> are classified
    Then the existing offer <existing_offer_id> should remain enrolled
    And the invalid offer <invalid_offer_id> should not be enrolled

    Examples:
      | ba_id  | existing_offer_id | segments | invalid_offer_id |
      | 777777 | 6000              | 999      | 9999             |
