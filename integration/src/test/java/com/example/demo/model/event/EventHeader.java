package com.example.demo.model.event;

import org.apache.avro.generic.GenericRecord;

public class EventHeader {
    private GenericRecord header;

    public EventHeader(GenericRecord header) {
        this.header = header;
    }

    public String getEventName() {
        return (String) header.get("eventName");
    }

    public Object getTrigger() {
        return header.get("trigger");
    }

    public GenericRecord getHeader() {
        return header;
    }

    @Override
    public String toString() {
        return "EventHeader{" +
                "header=" + header +
                '}';
    }
}

