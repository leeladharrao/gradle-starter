package com.example.demo.config;

public enum Environment {
    DEV("dev");

    private final String name;

    Environment(String name) {
        this.name = name;
    }

    public static Environment fromString(String envName) {
        for (Environment env : Environment.values()) {
            if (env.name.equalsIgnoreCase(envName)) {
                return env;
            }
        }
        return DEV; // default to DEV
    }

    public String getName() {
        return name;
    }
}