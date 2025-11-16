package com.example.demo.model.event;

import org.apache.avro.generic.GenericRecord;

public class CustomerEvent extends SnapshotEvent {
    private GenericRecord payload;

    public CustomerEvent(GenericRecord header, GenericRecord payload) {
        super(header, payload);
        this.payload = payload;
    }

    public Integer getCustomerId() {
        return (Integer) payload.get("customerid");
    }

    public String getCustomerName() {
        return (String) payload.get("customername");
    }

    public Object getPresent() {
        return payload.get("present");
    }

    public Object getClassifications() {
        return payload.get("classifications");
    }
}