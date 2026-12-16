/*
 * Database connection configuration for TESTFORGE.
 *
 * Configuration is read in this order:
 * 1. Java system properties: db.url, db.username, db.password
 * 2. Environment variables: TESTFORGE_DB_URL, TESTFORGE_DB_USER,
 *    TESTFORGE_DB_PASSWORD
 * 3. Optional classpath file: /database.properties
 */
package com.mycompany.mavenproject3;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final Properties CONFIG = new Properties();
    private static String configLoadError;

    /*
     * The configuration file is optional during application startup.
     * Missing database.properties must not prevent JavaFX from opening.
     */
    static {
        try (InputStream input =
                     DatabaseConnection.class.getResourceAsStream(
                             "/database.properties"
                     )) {

            if (input != null) {
                CONFIG.load(input);
            }

        } catch (IOException e) {
            configLoadError = e.getMessage();
        }
    }

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {

        if (configLoadError != null) {
            throw new SQLException(
                    "Could not read database.properties: " + configLoadError
            );
        }

        String url = getValue("db.url", "TESTFORGE_DB_URL");
        String username = getValue("db.username", "TESTFORGE_DB_USER");
        String password = getValue("db.password", "TESTFORGE_DB_PASSWORD");

        if (url == null || url.isBlank()) {
            throw new SQLException(
                    "Database URL is not configured. Create " +
                    "src/main/resources/database.properties and set db.url, " +
                    "or define TESTFORGE_DB_URL."
            );
        }

        if (username == null || username.isBlank()) {
            throw new SQLException(
                    "Database username is not configured. Set db.username " +
                    "in database.properties or define TESTFORGE_DB_USER."
            );
        }

        if (password == null) {
            password = "";
        }

        return DriverManager.getConnection(
                url.trim(),
                username.trim(),
                password
        );
    }

    private static String getValue(
            String property,
            String environment
    ) {
        String systemValue = System.getProperty(property);

        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue.trim();
        }

        String envValue = System.getenv(environment);

        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }

        String configValue = CONFIG.getProperty(property);
        return configValue == null ? null : configValue.trim();
    }

    public static boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection.isValid(5);
        } catch (SQLException e) {
            return false;
        }
    }
}