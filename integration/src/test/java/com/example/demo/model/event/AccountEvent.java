package com.example.demo.model.event;

import org.apache.avro.generic.GenericRecord;

public class AccountEvent extends SnapshotEvent {
    private GenericRecord payload;

    public AccountEvent(GenericRecord header, GenericRecord payload) {
        super(header, payload);
        this.payload = payload;
    }

    public Integer getTargetId() {
        return (Integer) payload.get("targetid");
    }

    public Integer getCustomerId() {
        return (Integer) payload.get("customerid");
    }

    public String getTargetName() {
        return (String) payload.get("targetname");
    }

    public Object getPresent() {
        return payload.get("present");
    }

    public Object getClassifications() {
        return payload.get("classifications");
    }
}
