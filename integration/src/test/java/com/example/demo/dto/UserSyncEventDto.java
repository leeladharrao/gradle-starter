package com.example.demo.dto;

import com.example.demo.model.Account;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;

import java.util.Map;
import java.util.Objects;

/**
 * User Sync Event DTO
 * Data transfer object for Kafka user sync events
 * Uses Java record for immutability
 */
public record UserSyncEventDto(
        String accountId,
        String name,
        String email,
        String segmentId,
        String segmentName,
        String segmentCode,
        String batchId,
        String correlationId
) {
    /**
     * Creates UserSyncEventDto from Account model
     */
    public static UserSyncEventDto fromAccount(Account account, String batchId, String correlationId) {
        return new UserSyncEventDto(
                account.accountId(),
                account.accountName(),
                account.email(),
                account.segmentId(),
                null,
                null,
                batchId,
                correlationId
        );
    }

    /**
     * Creates UserSyncEventDto from Map (for backward compatibility)
     */
    public static UserSyncEventDto fromMap(Map<String, Object> accountData, Map<String, String> headers) {
        return new UserSyncEventDto(
                getString(accountData, "account_id"),
                getString(accountData, "account_name"),
                getString(accountData, "email"),
                getString(accountData, "segment_id"),
                getString(accountData, "segment_name"),
                getString(accountData, "segment_code"),
                headers != null ? headers.get("batch_id") : null,
                headers != null ? headers.get("correlation_id") : null
        );
    }

    /**
     * Converts to Avro GenericRecord
     */
    public GenericRecord toGenericRecord(org.apache.avro.Schema schema) {
        GenericRecord record = new GenericData.Record(schema);
        record.put("accountId", accountId);
        record.put("name", name);
        record.put("email", email);
        record.put("segmentId", segmentId);
        record.put("segmentName", segmentName);
        record.put("segmentCode", segmentCode);
        record.put("batchId", batchId);
        record.put("correlationId", correlationId);
        return record;
    }

    private static String getString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }
}

