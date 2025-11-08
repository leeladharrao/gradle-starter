package com.example.demo.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericRecord;
import org.apache.avro.generic.GenericRecordBuilder;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class AvroRecordBuilder {

    private final Schema schema;
    private final ObjectMapper objectMapper;

    public AvroRecordBuilder() {
        try {
            // Load schema from classpath
            InputStream inputStream = getClass().getClassLoader()
                .getResourceAsStream("avro/schema/snapshot-event.avsc");
            if (inputStream == null) {
                throw new RuntimeException("Avro schema file not found: avro/schema/snapshot-event.avsc");
            }
            Schema.Parser parser = new Schema.Parser();
            this.schema = parser.parse(inputStream);
            this.objectMapper = new ObjectMapper();
            inputStream.close();
        } catch (Exception e) {
            throw new RuntimeException("Failed to load Avro schema", e);
        }
    }

    public GenericRecord buildSnapshotEvent(Map<String, String> messageData) {
        try {
            // Build header
            Schema headerSchema = schema.getField("header").schema();
            GenericRecordBuilder headerBuilder = new GenericRecordBuilder(headerSchema);
            headerBuilder.set("eventName", messageData.get("eventName"));
            
            // Build trigger array (default to ["eventtrigger", "API"] or from data)
            List<String> triggers = new ArrayList<>();
            if (messageData.containsKey("trigger")) {
                triggers.add(messageData.get("trigger"));
            } else {
                triggers.add("eventtrigger");
                triggers.add("API");
            }
            headerBuilder.set("trigger", triggers);
            GenericRecord header = headerBuilder.build();

            // Build payload
            Schema payloadSchema = schema.getField("payload").schema();
            GenericRecordBuilder payloadBuilder = new GenericRecordBuilder(payloadSchema);
            
            // Set basic fields
            if (messageData.containsKey("myid")) {
                payloadBuilder.set("myid", Long.parseLong(messageData.get("myid")));
            }
            if (messageData.containsKey("myname")) {
                payloadBuilder.set("myname", messageData.get("myname"));
            }

            // Build present array
            List<GenericRecord> presentmapids = new ArrayList<>();
            if (messageData.containsKey("mapid") && messageData.containsKey("mapname")) {
                Schema mapidSchema = payloadSchema.getField("present").schema().getElementType();
                GenericRecordBuilder mapidBuilder = new GenericRecordBuilder(mapidSchema);
                mapidBuilder.set("mapid", Integer.parseInt(messageData.get("mapid")));
                mapidBuilder.set("mapname", messageData.get("mapname"));
                presentmapids.add(mapidBuilder.build());
            }
            payloadBuilder.set("present", presentmapids);

            // Build classifications (default empty)
            Schema classificationsSchema = payloadSchema.getField("classifications").schema();
            GenericRecordBuilder classificationsBuilder = new GenericRecordBuilder(classificationsSchema);
            classificationsBuilder.set("enrolled", new ArrayList<>());
            classificationsBuilder.set("unenrolled", new ArrayList<>());
            GenericRecord classifications = classificationsBuilder.build();
            payloadBuilder.set("classifications", classifications);

            GenericRecord payload = payloadBuilder.build();

            // Build root record
            GenericRecordBuilder rootBuilder = new GenericRecordBuilder(schema);
            rootBuilder.set("header", header);
            rootBuilder.set("payload", payload);

            return rootBuilder.build();
        } catch (Exception e) {
            throw new RuntimeException("Failed to build Avro record", e);
        }
    }

    public GenericRecord buildFromJson(String jsonString) {
        try {
            JsonNode jsonNode = objectMapper.readTree(jsonString);
            return buildFromJsonNode(jsonNode);
        } catch (Exception e) {
            throw new RuntimeException("Failed to build Avro record from JSON", e);
        }
    }

    private GenericRecord buildFromJsonNode(JsonNode jsonNode) {
        GenericRecordBuilder rootBuilder = new GenericRecordBuilder(schema);
        
        // Build header
        JsonNode headerNode = jsonNode.get("header");
        if (headerNode != null) {
            rootBuilder.set("header", buildHeader(headerNode));
        }
        
        // Build payload
        JsonNode payloadNode = jsonNode.get("payload");
        if (payloadNode != null) {
            rootBuilder.set("payload", buildPayload(payloadNode));
        }
        
        return rootBuilder.build();
    }

    private GenericRecord buildHeader(JsonNode headerNode) {
        Schema headerSchema = schema.getField("header").schema();
        GenericRecordBuilder headerBuilder = new GenericRecordBuilder(headerSchema);
        
        if (headerNode.has("eventName")) {
            headerBuilder.set("eventName", headerNode.get("eventName").asText());
        }
        
        if (headerNode.has("trigger")) {
            List<String> triggers = new ArrayList<>();
            headerNode.get("trigger").forEach(node -> triggers.add(node.asText()));
            headerBuilder.set("trigger", triggers);
        }
        
        return headerBuilder.build();
    }

    private GenericRecord buildPayload(JsonNode payloadNode) {
        Schema payloadSchema = schema.getField("payload").schema();
        GenericRecordBuilder payloadBuilder = new GenericRecordBuilder(payloadSchema);
        
        if (payloadNode.has("myid")) {
            payloadBuilder.set("myid", payloadNode.get("myid").asLong());
        }
        
        if (payloadNode.has("myname")) {
            payloadBuilder.set("myname", payloadNode.get("myname").asText());
        }
        
        // Build present array
        if (payloadNode.has("present")) {
            List<GenericRecord> presentmapids = new ArrayList<>();
            Schema mapidSchema = payloadSchema.getField("present").schema().getElementType();
            payloadNode.get("present").forEach(mapidNode -> {
                GenericRecordBuilder mapidBuilder = new GenericRecordBuilder(mapidSchema);
                if (mapidNode.has("mapid")) {
                    mapidBuilder.set("mapid", mapidNode.get("mapid").asInt());
                }
                if (mapidNode.has("mapname")) {
                    mapidBuilder.set("mapname", mapidNode.get("mapname").asText());
                }
                presentmapids.add(mapidBuilder.build());
            });
            payloadBuilder.set("present", presentmapids);
        } else {
            payloadBuilder.set("present", new ArrayList<>());
        }
        
        // Build classifications
        if (payloadNode.has("classifications")) {
            payloadBuilder.set("classifications", buildClassifications(payloadNode.get("classifications"), payloadSchema));
        } else {
            Schema classificationsSchema = payloadSchema.getField("classifications").schema();
            GenericRecordBuilder classificationsBuilder = new GenericRecordBuilder(classificationsSchema);
            classificationsBuilder.set("enrolled", new ArrayList<>());
            classificationsBuilder.set("unenrolled", new ArrayList<>());
            payloadBuilder.set("classifications", classificationsBuilder.build());
        }
        
        return payloadBuilder.build();
    }

    private GenericRecord buildClassifications(JsonNode classificationsNode, Schema payloadSchema) {
        Schema classificationsSchema = payloadSchema.getField("classifications").schema();
        GenericRecordBuilder classificationsBuilder = new GenericRecordBuilder(classificationsSchema);
        
        // Build enrolled
        List<GenericRecord> enrolled = new ArrayList<>();
        if (classificationsNode.has("enrolled")) {
            Schema enrolledSchema = classificationsSchema.getField("enrolled").schema().getElementType();
            classificationsNode.get("enrolled").forEach(mapidNode -> {
                GenericRecordBuilder mapidBuilder = new GenericRecordBuilder(enrolledSchema);
                if (mapidNode.has("mapid")) {
                    mapidBuilder.set("mapid", mapidNode.get("mapid").asInt());
                }
                if (mapidNode.has("mapname")) {
                    mapidBuilder.set("mapname", mapidNode.get("mapname").asText());
                }
                enrolled.add(mapidBuilder.build());
            });
        }
        classificationsBuilder.set("enrolled", enrolled);
        
        // Build unenrolled
        List<GenericRecord> unenrolled = new ArrayList<>();
        if (classificationsNode.has("unenrolled")) {
            Schema unenrolledSchema = classificationsSchema.getField("unenrolled").schema().getElementType();
            classificationsNode.get("unenrolled").forEach(mapidNode -> {
                GenericRecordBuilder mapidBuilder = new GenericRecordBuilder(unenrolledSchema);
                if (mapidNode.has("mapid")) {
                    mapidBuilder.set("mapid", mapidNode.get("mapid").asInt());
                }
                if (mapidNode.has("mapname")) {
                    mapidBuilder.set("mapname", mapidNode.get("mapname").asText());
                }
                unenrolled.add(mapidBuilder.build());
            });
        }
        classificationsBuilder.set("unenrolled", unenrolled);
        
        return classificationsBuilder.build();
    }

    public Schema getSchema() {
        return schema;
    }
}

