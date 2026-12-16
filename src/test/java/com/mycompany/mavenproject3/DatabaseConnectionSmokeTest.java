package com.mycompany.mavenproject3;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class DatabaseConnectionSmokeTest {

    @Test
    void connectsAndFindsTheInstalledTestForgeSchemaWhenCiDatabaseIsConfigured() throws Exception {
        assumeTrue(
                System.getenv("TESTFORGE_DB_URL") != null,
                "A disposable MySQL database is configured only in CI."
        );

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT (SELECT COUNT(*) FROM users) + "
                     + "(SELECT COUNT(*) FROM projects) + "
                     + "(SELECT COUNT(*) FROM test_run_cases)"
             )) {
            assertTrue(connection.isValid(5));
            assertTrue(result.next());
            assertTrue(result.getLong(1) >= 0);
        }
    }
}
