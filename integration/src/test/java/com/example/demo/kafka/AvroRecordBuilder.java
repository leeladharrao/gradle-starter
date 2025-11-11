package com.example.demo.kafka;

import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;
import org.apache.avro.io.DatumReader;
import org.apache.avro.io.Decoder;
import org.apache.avro.io.DecoderFactory;
import org.apache.avro.specific.SpecificDatumReader;

import java.io.InputStream;
import java.util.*;
import java.util.logging.Logger;

/**
 * Utility class for building Avro records from the snapshot-event schema.
 * This class reads the Avro schema and builds GenericRecord objects.
 */
public class AvroRecordBuilder {
    private static final Logger logger = Logger.getLogger(AvroRecordBuilder.class.getName());
    private static final String SCHEMA_PATH = "avro/schema/snapshot-event.avsc";
    private Schema schema;
    
    public AvroRecordBuilder() {
        loadSchema();
    }
    
    /**
     * Loads the Avro schema from the classpath
     */
    private void loadSchema() {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(SCHEMA_PATH)) {
            if (inputStream == null) {
                throw new RuntimeException("Avro schema file not found: " + SCHEMA_PATH);
            }
            Schema.Parser parser = new Schema.Parser();
            schema = parser.parse(inputStream);
            logger.info("Avro schema loaded successfully: " + schema.getFullName());
        } catch (Exception e) {
            logger.severe("Failed to load Avro schema: " + e.getMessage());
            throw new RuntimeException("Failed to load Avro schema", e);
        }
    }
    
    /**
     * Builds a SnapshotEvent Avro record from header and payload data
     * 
     * @param headerData map containing eventName and trigger
     * @param payloadData map containing myid, myname, present segments, etc.
     * @return GenericRecord representing the SnapshotEvent
     */
    public GenericRecord buildSnapshotEvent(Map<String, Object> headerData, Map<String, Object> payloadData) {
        try {
            GenericRecord snapshotEvent = new GenericData.Record(schema);
            
            // Build header
            GenericRecord header = buildHeader(headerData);
            snapshotEvent.put("header", header);
            
            // Build payload
            GenericRecord payload = buildPayload(payloadData);
            snapshotEvent.put("payload", payload);
            
            return snapshotEvent;
        } catch (Exception e) {
            logger.severe("Failed to build Avro record: " + e.getMessage());
            throw new RuntimeException("Failed to build Avro record", e);
        }
    }
    
    /**
     * Builds the EventHeader record
     */
    private GenericRecord buildHeader(Map<String, Object> headerData) {
        Schema headerSchema = schema.getField("header").schema();
        GenericRecord header = new GenericData.Record(headerSchema);
        
        String eventName = (String) headerData.getOrDefault("eventName", "user-sync-event");
        header.put("eventName", eventName);
        
        @SuppressWarnings("unchecked")
        List<String> trigger = (List<String>) headerData.getOrDefault("trigger", Collections.singletonList("user-sync"));
        header.put("trigger", trigger != null ? trigger : Collections.emptyList());
        
        return header;
    }
    
    /**
     * Builds the EventPayload record
     */
    private GenericRecord buildPayload(Map<String, Object> payloadData) {
        Schema payloadSchema = schema.getField("payload").schema();
        GenericRecord payload = new GenericData.Record(payloadSchema);
        
        // Set myid and myname
        Object myid = payloadData.get("myid");
        Object myname = payloadData.get("myname");
        payload.put("myid", myid != null ? convertToLong(myid) : null);
        payload.put("myname", myname);
        payload.put("targetid", null);
        payload.put("targetname", null);
        
        // Build present segments array
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> presentSegments = (List<Map<String, Object>>) payloadData.get("present");
        if (presentSegments != null) {
            List<GenericRecord> segmentRecords = new ArrayList<>();
            for (Map<String, Object> segmentData : presentSegments) {
                GenericRecord segment = buildSegment(segmentData, payloadSchema.getField("present").schema().getElementType());
                segmentRecords.add(segment);
            }
            payload.put("present", segmentRecords);
        } else {
            payload.put("present", Collections.emptyList());
        }
        
        // Build classifications (empty for now)
        GenericRecord classifications = buildClassifications(payloadSchema.getField("classifications").schema());
        payload.put("classifications", classifications);
        
        return payload;
    }
    
    /**
     * Builds a Segment record
     */
    private GenericRecord buildSegment(Map<String, Object> segmentData, Schema segmentSchema) {
        GenericRecord segment = new GenericData.Record(segmentSchema);
        
        Object segmentId = segmentData.get("segment");
        Object segmentName = segmentData.get("segmentname");
        Object mapId = segmentData.get("mapid");
        Object mapName = segmentData.get("mapname");
        
        segment.put("segment", segmentId != null ? convertToInt(segmentId) : null);
        segment.put("segmentname", segmentName);
        segment.put("mapid", mapId != null ? convertToInt(mapId) : null);
        segment.put("mapname", mapName);
        
        return segment;
    }
    
    /**
     * Builds a Classifications record with empty arrays
     */
    private GenericRecord buildClassifications(Schema classificationsSchema) {
        GenericRecord classifications = new GenericData.Record(classificationsSchema);
        classifications.put("enrolled", Collections.emptyList());
        classifications.put("unenrolled", Collections.emptyList());
        return classifications;
    }
    
    /**
     * Converts an object to Long
     */
    private Long convertToLong(Object value) {
        if (value == null) return null;
        if (value instanceof Long) return (Long) value;
        if (value instanceof Integer) return ((Integer) value).longValue();
        if (value instanceof String) return Long.parseLong((String) value);
        return Long.parseLong(value.toString());
    }
    
    /**
     * Converts an object to Integer
     */
    private Integer convertToInt(Object value) {
        if (value == null) return null;
        if (value instanceof Integer) return (Integer) value;
        if (value instanceof Long) return ((Long) value).intValue();
        if (value instanceof String) return Integer.parseInt((String) value);
        return Integer.parseInt(value.toString());
    }
}

