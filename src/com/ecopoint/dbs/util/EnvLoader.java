package com.ecopoint.dbs.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility untuk membaca konfigurasi sensitif dari file .env lokal
 * agar kredensial database tidak pernah ditulis langsung (hardcoded) di kode Java.
 */
public final class EnvLoader {

    private static final Map<String, String> CACHE = new HashMap<>();
    private static boolean loaded = false;

    private EnvLoader() {
    }

    private static synchronized void ensureLoaded() {
        if (loaded) {
            return;
        }
        Path envPath = Paths.get(".env");
        if (!Files.exists(envPath)) {
            Path fallback = Paths.get("d:/EcoPoint-DBS/.env");
            if (Files.exists(fallback)) {
                envPath = fallback;
            }
        }
        if (Files.exists(envPath)) {
            try {
                for (String line : Files.readAllLines(envPath)) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                        continue;
                    }
                    if (trimmed.startsWith("export ")) {
                        trimmed = trimmed.substring(7).trim();
                    }
                    int sep = trimmed.indexOf('=');
                    if (sep > 0) {
                        String key = trimmed.substring(0, sep).trim();
                        String value = stripMatchingQuotes(trimmed.substring(sep + 1).trim());
                        CACHE.put(key, value);
                    }
                }
            } catch (IOException e) {
                throw new IllegalStateException("Gagal membaca file .env: " + e.getMessage(), e);
            }
        }
        loaded = true;
    }

    /**
     * Mengambil nilai variabel konfigurasi dari .env atau environment variable sistem.
     */
    public static String load(String key) {
        ensureLoaded();
        String value = CACHE.get(key);
        if (value == null || value.isBlank()) {
            value = System.getenv(key);
        }
        return value;
    }

    private static String stripMatchingQuotes(String value) {
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }
}
