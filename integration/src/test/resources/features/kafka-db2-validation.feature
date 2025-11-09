Feature: Send Kafka event and validate DB2 data

  @integration @kafka @db2 @avro
  Scenario: Send dynamic Avro or JSON message and verify DB2 record
    Given a Kafka message with dynamic values
      | eventName       | user-updated     |
      | myid            | 12345            |
      | myname          | User             |
      | mapid           | 12               |
      | mapname         | mapid12          |
    When the message is sent to Kafka topic "user-events"
    Then validate the record in DB2 with query "SELECT * FROM USER_TABLE WHERE myid = 12345"

