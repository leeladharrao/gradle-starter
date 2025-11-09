package com.example.demo.kafka;

import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;

import java.util.List;
import java.util.Map;

/**
 * Utility to dynamically build Avro records for integration testing.
 *
 * <p>Use this to generate headers and payloads that match your application schema.
 * You can plug in the same Avro schema files used in your main app.
 */
public class AvroRecordBuilder {

    private final Schema schema;
    private final GenericRecord record;

    /**
     * Create a new Avro record builder from a schema definition.
     *
     * @param schema Avro Schema for the record
     */
    public AvroRecordBuilder(Schema schema) {
        this.schema = schema;
        this.record = new GenericData.Record(schema);
    }

    /**
     * Set a field on the Avro record.
     *
     * @param fieldName the field name in the schema
     * @param value     the value to set
     * @return this builder
     */
    public AvroRecordBuilder set(String fieldName, Object value) {
        record.put(fieldName, value);
        return this;
    }

    /**
     * Build and return the final Avro record.
     *
     * @return GenericRecord ready to send
     */
    public GenericRecord build() {
        validateRecord();
        return record;
    }

    /**
     * Optional: validate required fields before publishing.
     */
    private void validateRecord() {
        List<Schema.Field> fields = schema.getFields();
        for (Schema.Field field : fields) {
            if (field.defaultVal() == null && record.get(field.name()) == null) {
                throw new IllegalArgumentException("Missing required field: " + field.name());
            }
        }
    }

    /**
     * Create an Avro record from a Map of values.
     */
    public static GenericRecord fromMap(Schema schema, Map<String, Object> values) {
        AvroRecordBuilder builder = new AvroRecordBuilder(schema);
        values.forEach(builder::set);
        return builder.build();
    }
}
