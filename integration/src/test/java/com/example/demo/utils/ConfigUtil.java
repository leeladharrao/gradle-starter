package com.example.demo.utils;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class ConfigUtil {
    private final Environment environment;

    public ConfigUtil(Environment environment) {
        this.environment = environment;
    }

    public String getProperty(String key) {
        return environment.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        return environment.getProperty(key, defaultValue);
    }

    public Integer getIntProperty(String key) {
        String value = environment.getProperty(key);
        return value != null ? Integer.parseInt(value) : null;
    }

    public Integer getIntProperty(String key, Integer defaultValue) {
        String value = environment.getProperty(key);
        return value != null ? Integer.parseInt(value) : defaultValue;
    }

    public Boolean getBooleanProperty(String key) {
        String value = environment.getProperty(key);
        return value != null ? Boolean.parseBoolean(value) : null;
    }

    public Boolean getBooleanProperty(String key, Boolean defaultValue) {
        String value = environment.getProperty(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }

    public boolean isProfileActive(String profile) {
        String[] activeProfiles = environment.getActiveProfiles();
        for (String activeProfile : activeProfiles) {
            if (activeProfile.equals(profile)) {
                return true;
            }
        }
        return false;
    }
}
