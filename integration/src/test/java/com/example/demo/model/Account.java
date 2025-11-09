package com.example.demo.model;

import java.util.Map;
import java.util.Objects;

/**
 * Account domain model
 * Immutable record representing account data from PostgreSQL
 */
public record Account(
        String accountId,
        String accountName,
        String email,
        String segmentId
) {
    /**
     * Creates Account from Map (for backward compatibility during migration)
     */
    public static Account fromMap(Map<String, Object> map) {
        return new Account(
                getString(map, "account_id"),
                getString(map, "account_name"),
                getString(map, "email"),
                getString(map, "segment_id")
        );
    }

    /**
     * Converts Account to Map (for backward compatibility)
     */
    public Map<String, Object> toMap() {
        return Map.of(
                "account_id", Objects.toString(accountId, ""),
                "account_name", Objects.toString(accountName, ""),
                "email", Objects.toString(email, ""),
                "segment_id", Objects.toString(segmentId, "")
        );
    }

    private static String getString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }
}

