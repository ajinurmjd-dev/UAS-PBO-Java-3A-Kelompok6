package com.ecopoint.dbs.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility untuk membaca konfigurasi sensitif dari file .env lokal
 * agar kredensial database tidak pernah ditulis langsung (hardcoded) di kode Java.
 */
public final class EnvLoader {

    private static final Logger LOGGER = Logger.getLogger(EnvLoader.class.getName());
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
            Path parentEnv = Paths.get("../.env");
            if (Files.exists(parentEnv)) {
                envPath = parentEnv;
            } else {
                Path fallback = Paths.get("d:/EcoPoint-DBS/.env");
                if (Files.exists(fallback)) {
                    envPath = fallback;
                }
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
                LOGGER.log(Level.SEVERE, "Gagal membaca file konfigurasi .env.", e);
                throw new IllegalStateException("Gagal membaca konfigurasi lingkungan aplikasi.", e);
            }
        }
        loaded = true;
    }

    /**
     * Mengambil nilai variabel konfigurasi dari environment variable sistem atau file .env.
     */
    public static String load(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            ensureLoaded();
            value = CACHE.get(key);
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
