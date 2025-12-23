package com.example.demo.validator;

import com.example.demo.connectors.IDatabase2Connector;
import com.example.demo.utils.LoggerUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EventStoreValidator extends CommonValidator {

    @Autowired
    private IDatabase2Connector database2Connector;

    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();

    public void validateEventStore(Integer baId, List<com.example.demo.model.offer.OfferState> expectedOffers, String expectedEventType) {
        try {
            String eventKey = String.valueOf(baId);
            List<String> events = database2Connector.queryEventStore(eventKey);

            validateCondition(events != null && !events.isEmpty(), "No events found in EVENT_STORE for BA: " + baId);
            
            // Assuming the latest event or we iterate to find the matching one. 
            // For this test, taking the first one (or last?) as usually we clean up or have unique IDs.
            String payloadJson = events.get(0); 
            LoggerUtil.info("Validating Payload: " + payloadJson);

            com.fasterxml.jackson.databind.JsonNode root = objectMapper.readTree(payloadJson);

            // 1. Validate Root Event ID
            validateCondition(root.has("eventId"), "Payload missing 'eventId'");
            String eventId = root.get("eventId").asText();
            validateCondition(eventId != null && !eventId.isEmpty(), "eventId is empty");
            // If we expected a specific eventId we could check it, but usually it's generated.

            // 2. Validate Event Object (Event Name)
            validateCondition(root.has("eventObject"), "Payload missing 'eventObject'");
            String eventObject = root.get("eventObject").asText();
            validateCondition("ENROLLMENT_UPDATE".equals(eventObject), 
                    "Expected eventObject 'ENROLLMENT_UPDATE', but got: " + eventObject);

            // 3. Validate Event Array
            validateCondition(root.has("event") && root.get("event").isArray(), "Payload missing 'event' array");
            com.fasterxml.jackson.databind.JsonNode eventArray = root.get("event");

            // 4. Validate specific enrollments
            for (com.example.demo.model.offer.OfferState offer : expectedOffers) {
                Integer offerId = offer.getOfferId();
                boolean found = false;
                for (com.fasterxml.jackson.databind.JsonNode node : eventArray) {
                    com.fasterxml.jackson.databind.JsonNode enrollment = node.get("enrollments");
                    if (enrollment != null && enrollment.has("offerId") && enrollment.get("offerId").asInt() == offerId) {
                        found = true;
                        
                        // Validate Event Type
                        validateCondition(enrollment.has("type"), "Enrollment missing 'type'");
                        String type = enrollment.get("type").asText();
                         // expectedEventType could be NEW_ENROLLMENT or RENEWAL
                         // Use strict check if provided, or just presence
                        if (expectedEventType != null) {
                             validateCondition(expectedEventType.equals(type), 
                                     "Expected enrollment type '" + expectedEventType + "' for offer " + offerId + ", got: " + type);
                        }

                        // Validate ID presence
                        validateCondition(enrollment.has("id"), "Enrollment missing 'id'");

                        // Validate Offer Name presence (Static check)
                        validateCondition(enrollment.has("offerName"), "Enrollment missing 'offerName'");
                        
                        break;
                    }
                }
                validateCondition(found, "Offer " + offerId + " not found in event payload enrollments");
            }

            LoggerUtil.info("EVENT_STORE validations passed for BA: " + baId);
        } catch (Exception e) {
            LoggerUtil.error("Event Store Validation Failed", e);
            validateCondition(false, "Validation failed: " + e.getMessage());
        }
    }
}
