package com.example.demo.utils;

import com.example.demo.model.TestAccountData;
import com.example.demo.model.TestSegmentData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Utility class for building Avro GenericRecords
 * Creates Avro messages from test data using Avro schema
 */
@Component
@Slf4j
public class AvroRecordBuilder {

    private final AvroSchemaLoader schemaLoader;
    private final TestDataGenerator dataGenerator;

    public AvroRecordBuilder(AvroSchemaLoader schemaLoader, TestDataGenerator dataGenerator) {
        this.schemaLoader = schemaLoader;
        this.dataGenerator = dataGenerator;
    }

    /**
     * Build complete Avro record from test account data
     * Returns GenericRecord that matches AccountEvent schema
     */
    public GenericRecord buildAccountEventRecord(TestAccountData account) {
        log.debug("Building Avro record for account: {}", account);

        try {
            Schema schema = schemaLoader.loadAccountEventSchema();
            GenericRecord record = new GenericData.Record(schema);

            // Build header
            GenericRecord headerRecord = buildHeaderRecord(schema, "Batch");
            record.put("header", headerRecord);

            // Build payload
            GenericRecord payloadRecord = buildPayloadRecord(schema, account);
            record.put("payload", payloadRecord);

            log.info("Avro record built successfully for targetId: {}", account.getTargetId());
            return record;
        } catch (Exception e) {
            log.error("Failed to build Avro record", e);
            throw new RuntimeException("Failed to build Avro record", e);
        }
    }

    /**
     * Build header section of Avro record
     */
    private GenericRecord buildHeaderRecord(Schema schema, String trigger) {
        try {
            Schema headerSchema = schema.getField("header").schema();
            GenericRecord headerRecord = new GenericData.Record(headerSchema);

            headerRecord.put("eventName", "ACCOUNT_ENRICHMENT");
            headerRecord.put("trigger", Arrays.asList(trigger));

            log.debug("Header record built: eventName=ACCOUNT_ENRICHMENT, trigger={}", trigger);
            return headerRecord;
        } catch (Exception e) {
            log.error("Failed to build header record", e);
            throw new RuntimeException("Failed to build header record", e);
        }
    }

    /**
     * Build payload section of Avro record
     */
    private GenericRecord buildPayloadRecord(Schema schema, TestAccountData account) {
        try {
            Schema payloadSchema = schema.getField("payload").schema();
            GenericRecord payloadRecord = new GenericData.Record(payloadSchema);

            payloadRecord.put("targetid", account.getTargetId());
            payloadRecord.put("targetname", account.getTargetName());

            // Build present segments array
            List<GenericRecord> presentSegmentRecords = buildSegmentRecords(
                    payloadSchema, account.getPresentSegments()
            );
            payloadRecord.put("present", presentSegmentRecords);

            // Build classifications
            GenericRecord classificationsRecord = buildClassificationsRecord(
                    payloadSchema, account.getEnrolledSegments(), account.getUnenrolledSegments()
            );
            payloadRecord.put("classifications", classificationsRecord);

            log.debug("Payload record built: targetId={}, targetName={}, presentSegments={}",
                    account.getTargetId(), account.getTargetName(), presentSegmentRecords.size());
            return payloadRecord;
        } catch (Exception e) {
            log.error("Failed to build payload record", e);
            throw new RuntimeException("Failed to build payload record", e);
        }
    }

    /**
     * Build segment records array
     */
    private List<GenericRecord> buildSegmentRecords(Schema schema, List<TestSegmentData> segments) {
        List<GenericRecord> segmentRecords = new ArrayList<>();

        try {
            // Get Segment schema from Payload
            Schema payloadSchema = schema;
            Schema presentSchema = payloadSchema.getField("present").schema();
            Schema segmentSchema = presentSchema.getElementType();

            for (TestSegmentData segment : segments) {
                GenericRecord segmentRecord = new GenericData.Record(segmentSchema);
                segmentRecord.put("segment", segment.getSegment());
                segmentRecord.put("segmentname", segment.getSegmentName());
                segmentRecords.add(segmentRecord);
            }

            log.debug("Built {} segment records", segmentRecords.size());
        } catch (Exception e) {
            log.error("Failed to build segment records", e);
            throw new RuntimeException("Failed to build segment records", e);
        }

        return segmentRecords;
    }

    /**
     * Build classifications (enrolled/unenrolled segments)
     */
    private GenericRecord buildClassificationsRecord(
            Schema schema,
            List<TestSegmentData> enrolledSegments,
            List<TestSegmentData> unenrolledSegments) {

        try {
            Schema payloadSchema = schema;
            Schema classificationsSchema = payloadSchema.getField("classifications").schema();
            GenericRecord classificationsRecord = new GenericData.Record(classificationsSchema);

            // Build enrolled segments
            List<GenericRecord> enrolledRecords = buildSegmentRecords(
                    schema, enrolledSegments
            );
            classificationsRecord.put("enrolled", enrolledRecords);

            // Build unenrolled segments
            List<GenericRecord> unenrolledRecords = buildSegmentRecords(
                    schema, unenrolledSegments
            );
            classificationsRecord.put("unenrolled", unenrolledRecords);

            log.debug("Classifications record built: enrolled={}, unenrolled={}",
                    enrolledRecords.size(), unenrolledRecords.size());
            return classificationsRecord;
        } catch (Exception e) {
            log.error("Failed to build classifications record", e);
            throw new RuntimeException("Failed to build classifications record", e);
        }
    }

    /**
     * Build Avro record with custom header trigger
     */
    public GenericRecord buildAccountEventRecordWithTrigger(
            TestAccountData account,
            String trigger) {

        log.debug("Building Avro record with trigger: {}", trigger);

        try {
            Schema schema = schemaLoader.loadAccountEventSchema();
            GenericRecord record = new GenericData.Record(schema);

            // Build header with custom trigger
            GenericRecord headerRecord = buildHeaderRecord(schema, trigger);
            record.put("header", headerRecord);

            // Build payload
            GenericRecord payloadRecord = buildPayloadRecord(schema, account);
            record.put("payload", payloadRecord);

            log.info("Avro record with trigger built successfully");
            return record;
        } catch (Exception e) {
            log.error("Failed to build Avro record with trigger", e);
            throw new RuntimeException("Failed to build Avro record with trigger", e);
        }
    }

    /**
     * Validate Avro record against schema
     */
    public boolean validateRecord(GenericRecord record, Schema schema) {
        try {
            // GenericRecord.schema() returns the schema it was created with
            Schema recordSchema = record.getSchema();
            return recordSchema.equals(schema);
        } catch (Exception e) {
            log.error("Failed to validate record", e);
            return false;
        }
    }

    /**
     * Get record field value (helpful for debugging)
     */
    public Object getRecordFieldValue(GenericRecord record, String fieldName) {
        try {
            return record.get(fieldName);
        } catch (Exception e) {
            log.warn("Failed to get field value: {}", fieldName, e);
            return null;
        }
    }

    /**
     * Log record details (for debugging)
     */
    public void logRecordDetails(GenericRecord record) {
        try {
            log.info("Avro Record Details:");
            Schema schema = record.getSchema();
            schema.getFields().forEach(field -> {
                Object value = record.get(field.name());
                log.info("  - {}: {}", field.name(), value);
            });
        } catch (Exception e) {
            log.error("Failed to log record details", e);
        }
    }
}