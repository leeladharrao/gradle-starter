package com.example.demo.context;

import java.util.HashMap;
import java.util.Map;

/**
 * Shared context for passing data between Cucumber steps
 */
public class TestContext {
    private Map<String, Object> context;

    public TestContext() {
        this.context = new HashMap<>();
    }

    public void set(String key, Object value) {
        context.put(key, value);
    }

    public Object get(String key) {
        return context.get(key);
    }

    public <T> T get(String key, Class<T> type) {
        Object value = context.get(key);
        if (value != null && type.isInstance(value)) {
            return type.cast(value);
        }
        return null;
    }

    public String getString(String key) {
        Object value = get(key);
        return value != null ? value.toString() : null;
    }

    public Integer getInteger(String key) {
        return get(key, Integer.class);
    }

    public void clear() {
        context.clear();
    }

    public boolean contains(String key) {
        return context.containsKey(key);
    }

    public void remove(String key) {
        context.remove(key);
    }
}