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

    public void validateEventStore(Integer baId) {
        try {
            String eventKey = String.valueOf(baId);
            List<String> events = database2Connector.queryEventStore(eventKey);

            validateCondition(events != null && !events.isEmpty(), "No events found in EVENT_STORE for BA: " + baId);
            LoggerUtil.info("EVENT_STORE validated for BA: " + baId);
        } catch (Exception e) {
            validateCondition(false, "Validation failed: " + e.getMessage());
        }
    }
}
