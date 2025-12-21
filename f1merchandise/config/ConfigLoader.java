package com.f1merchandise.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton configuration loader for application properties.
 * Loads properties from config.properties file in resources.
 */
public final class ConfigLoader {

    private static ConfigLoader instance;
    private final Properties properties;

    private static final String CONFIG_FILE = "config.properties";

    /**
     * Private constructor to prevent instantiation.
     * Loads properties from the configuration file.
     */
    private ConfigLoader() {
        this.properties = new Properties();
        loadProperties();
    }

    /**
     * Gets the singleton instance of ConfigLoader.
     *
     * @return the ConfigLoader instance
     */
    public static synchronized ConfigLoader getInstance() {
        if (instance == null) {
            instance = new ConfigLoader();
        }
        return instance;
    }

    /**
     * Loads properties from the configuration file.
     */
    private void loadProperties() {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (inputStream == null) {
                throw new RuntimeException("Configuration file '" + CONFIG_FILE + "' not found in resources");
            }
            properties.load(inputStream);
            System.out.println("Configuration loaded successfully from " + CONFIG_FILE);
        } catch (IOException exception) {
            throw new RuntimeException("Failed to load configuration file: " + exception.getMessage(), exception);
        }
    }

    /**
     * Gets a property value by key.
     *
     * @param key the property key
     * @return the property value, or null if not found
     */
    public String get(String key) {
        return properties.getProperty(key);
    }

    /**
     * Gets a property value by key with a default value.
     *
     * @param key          the property key
     * @param defaultValue the default value if key is not found
     * @return the property value, or the default value if not found
     */
    public String getOrDefault(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Gets an integer property value by key.
     *
     * @param key the property key
     * @return the integer value
     * @throws NumberFormatException if the value cannot be parsed as an integer
     */
    public int getInt(String key) {
        String value = get(key);
        if (value == null) {
            throw new RuntimeException("Property '" + key + "' not found");
        }
        return Integer.parseInt(value);
    }

    /**
     * Gets an integer property value by key with a default value.
     *
     * @param key          the property key
     * @param defaultValue the default value if key is not found or cannot be parsed
     * @return the integer value, or the default value
     */
    public int getIntOrDefault(String key, int defaultValue) {
        String value = get(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }
}
