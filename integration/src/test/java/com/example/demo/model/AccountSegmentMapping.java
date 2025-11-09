package com.example.demo.model;

import java.util.Map;
import java.util.Objects;

/**
 * Account with Segment Mapping domain model
 * Represents account data with joined segment information
 */
public record AccountSegmentMapping(
        String accountId,
        String accountName,
        String email,
        String segmentId,
        String segmentName,
        String segmentCode
) {
    /**
     * Creates AccountSegmentMapping from Map (for backward compatibility)
     */
    public static AccountSegmentMapping fromMap(Map<String, Object> map) {
        return new AccountSegmentMapping(
                getString(map, "account_id"),
                getString(map, "account_name"),
                getString(map, "email"),
                getString(map, "segment_id"),
                getString(map, "segment_name"),
                getString(map, "segment_code")
        );
    }

    /**
     * Converts to Map (for backward compatibility)
     */
    public Map<String, Object> toMap() {
        return Map.of(
                "account_id", Objects.toString(accountId, ""),
                "account_name", Objects.toString(accountName, ""),
                "email", Objects.toString(email, ""),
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

