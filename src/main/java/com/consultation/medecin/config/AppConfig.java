package com.consultation.medecin.config;

import framework.config.FrameworkConfig;


public final class AppConfig {

    private static final FrameworkConfig CONFIG = FrameworkConfig.load();

    private AppConfig() {
    }

    public static String get(String key, String defaultValue) {
        return CONFIG.get(key, defaultValue);
    }

    public static String get(String key, String envVariable, String defaultValue) {
        String env = System.getenv(envVariable);
        return env != null && !env.isBlank() ? env : CONFIG.get(key, defaultValue);
    }

    public static long getLong(String key, long defaultValue) {
        return CONFIG.getLong(key, defaultValue);
    }
}

