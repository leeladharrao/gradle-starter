package com.example.demo.context;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Shared cache for Cucumber test steps within a scenario.
 * Automatically cleared between scenarios.
 */
@Component
public class TestContext {

    private static final Logger log = LoggerFactory.getLogger(TestContext.class);

    private final Map<String, Object> contextData = new HashMap<>();

    public void set(String key, Object value) {
        log.debug("Caching key='{}' value='{}'", key, value);
        contextData.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        Object value = contextData.get(key);
        if (value == null) {
            log.warn("No value found in context for key '{}'", key);
            return null;
        }
        if (!type.isInstance(value)) {
            throw new IllegalArgumentException("Value for key '" + key + "' is not of type " + type.getSimpleName());
        }
        return (T) value;
    }

    public Object get(String key) {
        return contextData.get(key);
    }

    public boolean contains(String key) {
        return contextData.containsKey(key);
    }

    public void clear() {
        log.info("Clearing scenario context cache");
        contextData.clear();
    }

    @Override
    public String toString() {
        return "TestScenarioContext{" +
                "contextData=" + contextData +
                '}';
    }
}
