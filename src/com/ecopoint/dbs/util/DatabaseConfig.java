package com.ecopoint.dbs.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Penyedia koneksi JDBC ke PostgreSQL dengan parameter dari .env (tanpa hardcoded credentials).
 */
public final class DatabaseConfig {

    private static volatile boolean driverVerified = false;

    private DatabaseConfig() {
    }

    private static void ensureDriverLoaded() {
        if (driverVerified) {
            return;
        }
        try {
            Class.forName("org.postgresql.Driver");
            driverVerified = true;
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException(
                    "Driver PostgreSQL JDBC tidak ditemukan di classpath (lib/postgresql-*.jar).", ex);
        }
    }

    public static Connection getConnection() throws SQLException {
        String hostRaw = EnvLoader.load("DB_HOST");
        String portRaw = EnvLoader.load("DB_PORT");
        String dbRaw = EnvLoader.load("DB_NAME");
        String userRaw = EnvLoader.load("DB_USER");
        String password = EnvLoader.load("DB_PASSWORD");

        if (isBlank(hostRaw) || isBlank(portRaw) || isBlank(dbRaw) || isBlank(userRaw) || isBlank(password)) {
            throw new IllegalStateException(
                    "Konfigurasi .env belum lengkap (DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD).");
        }
        String host = hostRaw.trim();
        String dbName = dbRaw.trim();
        String user = userRaw.trim();

        if (!isSafeUrlSegment(host) || !isSafeUrlSegment(dbName)) {
            throw new IllegalStateException("Konfigurasi DB_HOST atau DB_NAME mengandung karakter tidak valid.");
        }

        int portNum;
        try {
            portNum = Integer.parseInt(portRaw.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalStateException("DB_PORT pada .env harus berupa angka valid.", ex);
        }
        if (portNum < 1 || portNum > 65535) {
            throw new IllegalStateException("DB_PORT pada .env harus berada di rentang 1-65535.");
        }

        ensureDriverLoaded();

        String sslMode = resolveSslMode(host);
        String url = String.format("jdbc:postgresql://%s:%d/%s", host, portNum, dbName);
        Properties props = new Properties();
        props.setProperty("user", user);
        props.setProperty("password", password);
        props.setProperty("connectTimeout", "5");
        props.setProperty("socketTimeout", "15");
        props.setProperty("ApplicationName", "EcoPoint-DBS");
        props.setProperty("sslmode", sslMode);
        props.setProperty("options", "-c lock_timeout=5000 -c statement_timeout=15000");
        return DriverManager.getConnection(url, props);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && conn.isValid(2);
        } catch (SQLException | RuntimeException ex) {
            return false;
        }
    }

    public static String getDatabaseName() {
        String dbName = EnvLoader.load("DB_NAME");
        return isBlank(dbName) ? "PostgreSQL" : dbName.trim();
    }

    public static String getConnectionSummary() {
        String host = EnvLoader.load("DB_HOST");
        String port = EnvLoader.load("DB_PORT");
        String dbName = EnvLoader.load("DB_NAME");
        if (isBlank(host) || isBlank(port) || isBlank(dbName)) {
            return "konfigurasi belum lengkap";
        }
        return dbName.trim() + "@" + host.trim() + ":" + port.trim();
    }

    private static String resolveSslMode(String host) {
        String configured = EnvLoader.load("DB_SSLMODE");
        if (!isBlank(configured)) {
            return configured.trim();
        }
        if ("localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host) || "::1".equals(host)) {
            return "prefer";
        }
        return "require";
    }

    private static boolean isSafeUrlSegment(String value) {
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (Character.isWhitespace(ch) || ch == '?' || ch == '&' || ch == '/') {
                return false;
            }
        }
        return true;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
