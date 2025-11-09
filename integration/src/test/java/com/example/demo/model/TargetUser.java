package com.example.demo.model;

import java.util.Map;
import java.util.Objects;

/**
 * Target User domain model
 * Represents user data from DB2 target_users table
 */
public record TargetUser(
        String id,
        String accountId,
        String name,
        String email,
        String segmentId
) {
    /**
     * Creates TargetUser from Map (for backward compatibility)
     */
    public static TargetUser fromMap(Map<String, Object> map) {
        return new TargetUser(
                getString(map, "id"),
                getString(map, "account_id"),
                getString(map, "name"),
                getString(map, "email"),
                getString(map, "segment_id", "segmentid") // Handle both naming conventions
        );
    }

    /**
     * Converts to Map (for backward compatibility)
     */
    public Map<String, Object> toMap() {
        return Map.of(
                "id", Objects.toString(id, ""),
                "account_id", Objects.toString(accountId, ""),
                "name", Objects.toString(name, ""),
                "email", Objects.toString(email, ""),
                "segment_id", Objects.toString(segmentId, "")
        );
    }

    private static String getString(Map<String, Object> map, String key) {
        return getString(map, key, key);
    }

    private static String getString(Map<String, Object> map, String key, String fallbackKey) {
        Object value = map.get(key);
        if (value == null && !key.equals(fallbackKey)) {
            value = map.get(fallbackKey);
        }
        return value != null ? value.toString() : null;
    }
}

