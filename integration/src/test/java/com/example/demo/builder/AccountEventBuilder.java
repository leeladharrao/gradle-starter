package com.example.demo.builder;

import com.example.demo.model.event.AccountEvent;
import org.apache.avro.generic.GenericRecord;

public class AccountEventBuilder extends EventBuilder {

    public AccountEvent build() {
        if (header == null) {
            throw new IllegalStateException("Header must be set");
        }
        if (payload == null) {
            throw new IllegalStateException("Payload must be set");
        }
        return new AccountEvent(header, payload);
    }

    @Override
    public AccountEventBuilder withHeader(GenericRecord header) {
        this.header = header;
        return this;
    }

    @Override
    public AccountEventBuilder withPayload(GenericRecord payload) {
        this.payload = payload;
        return this;
    }

    public AccountEventBuilder fromJson(String json) {
        // Parse JSON and set header/payload
        return this;
    }
}
