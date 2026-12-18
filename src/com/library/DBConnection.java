package com.library;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages MySQL JDBC connections using externalized configuration
 * (JVM system properties, environment variables, or a local .env file).
 */
public class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private DBConnection() {
    }

    /**
     * Loads key=value pairs from a local .env file if present.
     */
    static Map<String, String> loadDotEnv() {
        Map<String, String> values = new HashMap<>();
        Path envPath = Paths.get(".env");
        if (!Files.isRegularFile(envPath)) {
            return values;
        }
        try {
            List<String> lines = Files.readAllLines(envPath, StandardCharsets.UTF_8);
            for (String rawLine : lines) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int eqIndex = line.indexOf('=');
                if (eqIndex <= 0) {
                    continue;
                }
                String key = line.substring(0, eqIndex).trim();
                String val = line.substring(eqIndex + 1).trim();
                if ((val.startsWith("\"") && val.endsWith("\"") && val.length() >= 2)
                        || (val.startsWith("'") && val.endsWith("'") && val.length() >= 2)) {
                    val = val.substring(1, val.length() - 1);
                }
                values.put(key, val);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not read .env file: " + e.getMessage());
        }
        return values;
    }

    private static String resolveSetting(String sysProp, String envVar, Map<String, String> dotEnv, String fallback) {
        String propVal = System.getProperty(sysProp);
        if (propVal != null && !propVal.trim().isEmpty()) {
            return propVal.trim();
        }
        String envVal = System.getenv(envVar);
        if (envVal != null && !envVal.trim().isEmpty()) {
            return envVal.trim();
        }
        String fileVal = dotEnv.get(envVar);
        if (fileVal != null && !fileVal.trim().isEmpty()) {
            return fileVal.trim();
        }
        return fallback;
    }

    /**
     * Establishes a connection to the configured MySQL database.
     *
     * @return An active JDBC {@link Connection}.
     * @throws SQLException if configuration is missing or the database connection fails.
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found on classpath.", e);
        }

        Map<String, String> dotEnv = loadDotEnv();
        String url = resolveSetting("db.url", "DB_URL", dotEnv, DEFAULT_URL);
        String user = resolveSetting("db.user", "DB_USER", dotEnv, null);
        String password = resolveSetting("db.password", "DB_PASSWORD", dotEnv, null);

        if (user == null || password == null) {
            throw new SQLException(
                    "Database credentials are not configured. Set DB_USER and DB_PASSWORD "
                            + "environment variables or create a .env file from .env.example."
            );
        }

        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Closes a database connection safely.
     *
     * @param connection The Connection object to close.
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    /**
     * CLI smoke check to verify database configuration and connectivity.
     */
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("SUCCESS: Database connection established!");
            }
        } catch (SQLException e) {
            System.err.println("FAILURE: Could not connect to database: " + e.getMessage());
            System.exit(1);
        }
    }
}
