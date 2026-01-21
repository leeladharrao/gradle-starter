package com.example.demo.connectors;

import com.example.demo.model.performance.EventRequest;
import com.example.demo.model.performance.EventResponse;

public interface IEventApiConnector {
    
    /**
     * Publishes a single event to the API
     * @param request The event request payload
     * @return EventResponse containing status and timing information
     */
    EventResponse publishEvent(EventRequest request);
    
    /**
     * Publishes multiple events to the API
     * @param requests List of event requests
     * @return List of EventResponse objects
     */
    java.util.List<EventResponse> publishEvents(java.util.List<EventRequest> requests);
    
    /**
     * Sets the base URL for the API
     * @param baseUrl The base URL
     */
    void setBaseUrl(String baseUrl);
    
    /**
     * Sets the authorization token
     * @param token The bearer token
     */
    void setAuthToken(String token);
}
