package com.example.demo.model.performance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse {
    private int statusCode;
    private String responseBody;
    private long responseTimeMs;
    private boolean success;
}
