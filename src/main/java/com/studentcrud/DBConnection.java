package com.studentcrud;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/**
 * Database connection utility class.
 * Reads Supabase PostgreSQL credentials from a .env file (or falls back to system environment variables).
 * Connects via JDBC with SSL enabled (required by Supabase).
 */
public class DBConnection {

    private static final Properties env = new Properties();

    // Load .env file on class initialization
    static {
        try (FileInputStream fis = new FileInputStream(".env")) {
            env.load(fis);
        } catch (IOException e) {
            System.out.println("[DBConnection] .env file not found — falling back to system environment variables.");
        }
    }

    /**
     * Retrieves a configuration value from the .env file, falling back to system environment variables.
     */
    private static String getEnv(String key) {
        String value = env.getProperty(key);
        if (value == null || value.isBlank()) {
            value = System.getenv(key);
        }
        return value;
    }

    /**
     * Establishes and returns a JDBC connection to the Supabase PostgreSQL database.
     *
     * @return a Connection object, or null if the connection fails
     */
    public static Connection connect() {
        try {
            String url      = getEnv("SUPABASE_DB_URL");
            String user     = getEnv("SUPABASE_DB_USER");
            String password = getEnv("SUPABASE_DB_PASSWORD");

            // Ensure SSL is enabled (required by Supabase)
            if (url != null && !url.contains("sslmode=")) {
                url += url.contains("?") ? "&sslmode=require" : "?sslmode=require";
            }
            // If using Supabase Connection Pooler (port 6543), we must disable prepared statements
            if (url != null && url.contains(":6543") && !url.contains("prepareThreshold=0")) {
                url += "&prepareThreshold=0";
            }

            System.out.println("[DBConnection] Connecting to Supabase...");
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("[DBConnection] Connected successfully!");
            return conn;

        } catch (Exception e) {
            System.err.println("[DBConnection] Connection failed: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
