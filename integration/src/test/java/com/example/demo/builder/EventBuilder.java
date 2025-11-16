package com.example.demo.builder;

import org.apache.avro.generic.GenericRecord;

public class EventBuilder {
    protected GenericRecord header;
    protected GenericRecord payload;

    public EventBuilder withHeader(GenericRecord header) {
        this.header = header;
        return this;
    }

    public EventBuilder withPayload(GenericRecord payload) {
        this.payload = payload;
        return this;
    }

    public GenericRecord getHeader() {
        return header;
    }

    public GenericRecord getPayload() {
        return payload;
    }
}