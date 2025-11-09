package com.example.demo.model;

import java.util.Map;
import java.util.Objects;

/**
 * Segment domain model
 * Immutable record representing segment data from PostgreSQL
 */
public record Segment(
        String segmentId,
        String segmentName,
        String segmentCode
) {
    /**
     * Creates Segment from Map (for backward compatibility during migration)
     */
    public static Segment fromMap(Map<String, Object> map) {
        return new Segment(
                getString(map, "segment_id"),
                getString(map, "segment_name"),
                getString(map, "segment_code")
        );
    }

    /**
     * Converts Segment to Map (for backward compatibility)
     */
    public Map<String, Object> toMap() {
        return Map.of(
                "segment_id", Objects.toString(segmentId, ""),
                "segment_name", Objects.toString(segmentName, ""),
                "segment_code", Objects.toString(segmentCode, "")
        );
    }

    private static String getString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }
}

