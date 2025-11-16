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