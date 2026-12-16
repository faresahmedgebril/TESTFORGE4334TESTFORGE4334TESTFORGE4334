/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream input =
                     DatabaseConnection.class.getResourceAsStream(
                             "/database.properties"
                     )) {

            if (input == null) {
                throw new IllegalStateException(
                        "database.properties was not found."
                );
            }

            CONFIG.load(input);

        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {

        String url = getValue(
                "db.url",
                "TESTFORGE_DB_URL"
        );

        String username = getValue(
                "db.username",
                "TESTFORGE_DB_USER"
        );

        String password = getValue(
                "db.password",
                "TESTFORGE_DB_PASSWORD"
        );

        return DriverManager.getConnection(
                url,
                username,
                password
        );
    }

    private static String getValue(
            String property,
            String environment
    ) {

        String systemValue = System.getProperty(property);

        if (systemValue != null) {
            return systemValue;
        }

        String envValue = System.getenv(environment);

        if (envValue != null) {
            return envValue;
        }

        return CONFIG.getProperty(property, "");
    }

    public static boolean testConnection() {

        try (Connection connection = getConnection()) {
            return connection.isValid(5);

        } catch (SQLException e) {
            return false;
        }
    }
}