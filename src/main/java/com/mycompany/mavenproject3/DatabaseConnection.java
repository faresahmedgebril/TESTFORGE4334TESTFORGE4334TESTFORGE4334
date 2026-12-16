package com.mycompany.mavenproject3;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final Properties CONFIG = loadConfiguration();

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = getValue("db.url", "TESTFORGE_DB_URL",
                "jdbc:mysql://localhost:3306/testforge?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        String username = getValue("db.username", "TESTFORGE_DB_USER", "root");
        String password = getValue("db.password", "TESTFORGE_DB_PASSWORD", "");

        if (!url.startsWith("jdbc:mysql:")) {
            throw new SQLException("TESTFORGE requires a MySQL JDBC URL. Check db.url or TESTFORGE_DB_URL.");
        }

        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException exception) {
            SQLException helpful = new SQLException(
                    "Cannot connect to TESTFORGE database. Check that MySQL/MariaDB is running, "
                    + "database 'testforge' exists, and db.url/db.username/db.password are correct. "
                    + "Original error: " + exception.getMessage(),
                    exception.getSQLState(),
                    exception.getErrorCode(),
                    exception
            );
            throw helpful;
        }
    }

    public static boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection.isValid(5);
        } catch (SQLException exception) {
            return false;
        }
    }

    private static Properties loadConfiguration() {
        Properties properties = new Properties();
        Path externalFile = Path.of(
                System.getProperty("user.home"),
                ".testforge",
                "database.properties"
        );

        if (Files.isRegularFile(externalFile)) {
            try (InputStream input = Files.newInputStream(externalFile)) {
                properties.load(input);
            } catch (IOException exception) {
                throw new ExceptionInInitializerError(
                        "Cannot read " + externalFile + ": " + exception.getMessage()
                );
            }
        }

        try (InputStream input = DatabaseConnection.class.getResourceAsStream("/database.properties")) {
            if (input != null) {
                Properties classpathProperties = new Properties();
                classpathProperties.load(input);
                for (String key : classpathProperties.stringPropertyNames()) {
                    properties.putIfAbsent(key, classpathProperties.getProperty(key));
                }
            }
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(
                    "Cannot read classpath database.properties: " + exception.getMessage()
            );
        }

        return properties;
    }

    private static String getValue(String property, String environment, String fallback) {
        String systemValue = System.getProperty(property);
        if (systemValue != null && !systemValue.isBlank()) {
            return systemValue.trim();
        }

        String environmentValue = System.getenv(environment);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue.trim();
        }

        String configuredValue = CONFIG.getProperty(property);
        if (configuredValue != null && !configuredValue.isBlank()) {
            return configuredValue.trim();
        }

        return fallback;
    }
}
