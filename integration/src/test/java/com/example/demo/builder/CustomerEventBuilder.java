package com.example.demo.builder;

import com.example.demo.model.event.CustomerEvent;
import org.apache.avro.generic.GenericRecord;

public class CustomerEventBuilder extends EventBuilder {

    public CustomerEvent build() {
        if (header == null) {
            throw new IllegalStateException("Header must be set");
        }
        if (payload == null) {
            throw new IllegalStateException("Payload must be set");
        }
        return new CustomerEvent(header, payload);
    }

    @Override
    public CustomerEventBuilder withHeader(GenericRecord header) {
        this.header = header;
        return this;
    }

    @Override
    public CustomerEventBuilder withPayload(GenericRecord payload) {
        this.payload = payload;
        return this;
    }

    public CustomerEventBuilder fromJson(String json) {
        // Parse JSON and set header/payload
        return this;
    }
}
