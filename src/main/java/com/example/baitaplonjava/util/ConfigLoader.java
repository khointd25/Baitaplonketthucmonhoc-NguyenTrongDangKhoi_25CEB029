package com.example.baitaplonjava.util;

import java.io.InputStream;
import java.util.Properties;

/**
 * Tiện ích tải cấu hình hệ thống từ các file .properties
 */
public class ConfigLoader {
    private static final Properties serverProps = new Properties();
    private static final Properties clientProps = new Properties();

    static {
        try (InputStream in = ConfigLoader.class.getResourceAsStream("/server.properties")) {
            if (in != null) {
                serverProps.load(in);
            }
        } catch (Exception e) {
            System.err.println("[ConfigLoader] Không thể tải server.properties: " + e.getMessage());
        }

        try (InputStream in = ConfigLoader.class.getResourceAsStream("/client.properties")) {
            if (in != null) {
                clientProps.load(in);
            }
        } catch (Exception e) {
            System.err.println("[ConfigLoader] Không thể tải client.properties: " + e.getMessage());
        }
    }

    public static String getServerProp(String key, String defaultValue) {
        return serverProps.getProperty(key, defaultValue);
    }

    public static int getServerPropInt(String key, int defaultValue) {
        String val = serverProps.getProperty(key);
        if (val == null) return defaultValue;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static String getClientProp(String key, String defaultValue) {
        return clientProps.getProperty(key, defaultValue);
    }

    public static int getClientPropInt(String key, int defaultValue) {
        String val = clientProps.getProperty(key);
        if (val == null) return defaultValue;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
