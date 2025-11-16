package com.example.demo.model.event;

import org.apache.avro.generic.GenericRecord;

public class SnapshotEvent {
    private GenericRecord header;
    private GenericRecord payload;

    public SnapshotEvent(GenericRecord header, GenericRecord payload) {
        this.header = header;
        this.payload = payload;
    }

    public GenericRecord getHeader() {
        return header;
    }

    public void setHeader(GenericRecord header) {
        this.header = header;
    }

    public GenericRecord getPayload() {
        return payload;
    }

    public void setPayload(GenericRecord payload) {
        this.payload = payload;
    }

    @Override
    public String toString() {
        return "SnapshotEvent{" +
                "header=" + header +
                ", payload=" + payload +
                '}';
    }
}
