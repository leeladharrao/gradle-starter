Feature: Send raw JSON Kafka event and validate DB2 data

  @integration @kafka @db2 @json
  Scenario: Send raw JSON string message (no Avro) and validate DB2
    Given initialize Kafka topic "user-events"
    And send message to event:
      """
      {
        "header": {
          "eventName": "user-updated",
          "trigger": ["eventtrigger", "API"]
        },
        "payload": {
          "myid": 12345,
          "myname": "User",
          "present": [
            {
              "mapid": 12,
              "mapname": "mapid12"
            }
          ]
        }
      }
      """
    When publish raw JSON message to topic "user-events"
    Then validate the record in DB2 with query "SELECT * FROM USER_TABLE WHERE myid = 12345"

  @integration @kafka @db2 @json @avro
  Scenario: Send JSON message, convert to Avro and validate DB2
    Given initialize Kafka topic "user-events"
    And send message to event:
      """
      {
        "header": {
          "eventName": "user-updated",
          "trigger": ["eventtrigger", "API"]
        },
        "payload": {
          "myid": 12345,
          "myname": "User",
          "present": [
            {
              "mapid": 12,
              "mapname": "mapid12"
            }
          ]
        }
      }
      """
    When build payload from JSON and publish to topic "user-events"
    Then validate the record in DB2 with query "SELECT * FROM USER_TABLE WHERE myid = 12345"

  @integration @kafka @db2 @json @headers
  Scenario: Send JSON message with custom headers and validate DB2
    Given initialize Kafka topic "user-events"
    And send message to event:
      """
      {
        "header": {
          "eventName": "user-updated",
          "trigger": ["eventtrigger", "API"]
        },
        "payload": {
          "myid": 12345,
          "myname": "User",
          "present": [
            {
              "mapid": 12,
              "mapname": "mapid12"
            }
          ]
        }
      }
      """
    When build payload from JSON and publish to topic "user-events" with headers
      | custom-header-1 | value1 |
      | custom-header-2 | value2 |
    Then validate the record in DB2 with query "SELECT * FROM USER_TABLE WHERE myid = 12345"

