/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;



import java.sql.*;
import java.util.*;

public class JdbcModuleRepository implements ModuleRepository {

    @Override
    public List<Map<String, Object>> findRows(Route route)
            throws SQLException {

        String sql = getSelectSQL(route);

        List<Map<String, Object>> rows = new ArrayList<>();

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            ResultSetMetaData metadata = rs.getMetaData();

            int columns = metadata.getColumnCount();

            while (rs.next()) {

                Map<String, Object> row = new LinkedHashMap<>();

                for (int i = 1; i <= columns; i++) {

                    row.put(
                            metadata.getColumnLabel(i),
                            rs.getObject(i)
                    );
                }

                rows.add(row);
            }
        }

        return rows;
    }

    private String getSelectSQL(Route route) {

        return switch (route) {

            case REQUIREMENTS -> """
                SELECT
                    r.requirement_id AS id,
                    r.requirement_key AS `ID`,
                    p.name AS `Project`,
                    r.title AS `Title`,
                    r.description AS `Description`,
                    r.priority AS `Priority`,
                    r.requirement_status AS `Status`

                FROM requirements r
                JOIN projects p
                    ON p.project_id = r.project_id

                ORDER BY r.created_at DESC
                """;

            case TEST_SUITES -> """
                SELECT
                    s.suite_id AS id,
                    p.name AS `Project`,
                    s.name AS `Suite Name`,
                    s.description AS `Description`,
                    COUNT(tc.test_case_id) AS `Test Cases`,
                    s.created_at AS `Created`

                FROM test_suites s

                JOIN projects p
                    ON p.project_id = s.project_id

                LEFT JOIN test_cases tc
                    ON tc.suite_id = s.suite_id

                GROUP BY
                    s.suite_id,
                    p.name,
                    s.name,
                    s.description,
                    s.created_at

                ORDER BY s.created_at DESC
                """;

            case TEST_CASES -> """
                WITH latest_results AS (
                    SELECT
                        rc.test_case_id,
                        rc.result,
                        ROW_NUMBER() OVER (
                            PARTITION BY rc.test_case_id
                            ORDER BY COALESCE(
                                rc.executed_at,
                                tr.created_at
                            ) DESC,
                            rc.run_case_id DESC
                        ) AS row_num

                    FROM test_run_cases rc

                    JOIN test_runs tr
                        ON tr.test_run_id = rc.test_run_id
                )

                SELECT
                    tc.test_case_id AS id,
                    tc.case_key AS `ID`,
                    tc.title AS `Title`,
                    COALESCE(s.name, 'Unassigned') AS `Suite`,
                    tc.priority AS `Priority`,
                    tc.case_status AS `Definition Status`,
                    COALESCE(lr.result, 'NOT_RUN') AS `Latest Result`

                FROM test_cases tc

                LEFT JOIN test_suites s
                    ON s.suite_id = tc.suite_id

                LEFT JOIN latest_results lr
                    ON lr.test_case_id = tc.test_case_id
                    AND lr.row_num = 1

                ORDER BY tc.created_at DESC
                """;

            case TEST_RUNS -> """
                SELECT
                    tr.test_run_id AS id,
                    tr.run_code AS `Run ID`,
                    tr.name AS `Run Name`,
                    p.name AS `Project`,
                    tr.environment AS `Environment`,
                    u.full_name AS `Executed By`,
                    tr.run_status AS `Status`,

                    COUNT(rc.run_case_id) AS `Total Cases`,

                    COALESCE(SUM(rc.result = 'PASS'), 0)
                        AS `Passed`,

                    COALESCE(SUM(rc.result = 'FAIL'), 0)
                        AS `Failed`,

                    COALESCE(SUM(rc.result = 'BLOCKED'), 0)
                        AS `Blocked`

                FROM test_runs tr

                JOIN projects p
                    ON p.project_id = tr.project_id

                JOIN users u
                    ON u.user_id = tr.started_by

                LEFT JOIN test_run_cases rc
                    ON rc.test_run_id = tr.test_run_id

                GROUP BY
                    tr.test_run_id,
                    tr.run_code,
                    tr.name,
                    p.name,
                    tr.environment,
                    u.full_name,
                    tr.run_status

                ORDER BY tr.created_at DESC
                """;

            case DEFECTS -> """
                SELECT
                    d.defect_id AS id,
                    d.defect_key AS `Defect ID`,
                    d.title AS `Title`,
                    p.name AS `Project`,
                    d.severity AS `Severity`,
                    d.priority AS `Priority`,
                    d.defect_status AS `Status`,
                    u.full_name AS `Reported By`

                FROM defects d

                JOIN projects p
                    ON p.project_id = d.project_id

                JOIN users u
                    ON u.user_id = d.reported_by

                ORDER BY d.created_at DESC
                """;

            case TEAM -> """
                SELECT
                    u.user_id AS id,
                    u.full_name AS `Name`,
                    u.email AS `Email`,
                    u.global_role AS `Role`,
                    u.account_status AS `Status`,
                    u.created_at AS `Joined`

                FROM users u

                ORDER BY u.created_at DESC
                """;

            default -> throw new IllegalArgumentException(
                    "Unsupported table page: " + route
            );
        };
    }

    @Override
    public void create(
            Route route,
            Map<String, String> values
    ) throws SQLException {

        switch (route) {

            case REQUIREMENTS -> createRequirement(values);

            case TEST_SUITES -> createSuite(values);

            case TEST_CASES -> createTestCase(values);

            case TEST_RUNS -> createTestRun(values);

            case DEFECTS -> createDefect(values);

            case TEAM -> createMember(values);

            default -> throw new IllegalArgumentException(
                    "Create is not supported for: " + route
            );
        }
    }

    private void createRequirement(
            Map<String, String> v
    ) throws SQLException {

        String sql = """
            INSERT INTO requirements (
                project_id,
                requirement_key,
                title,
                description,
                priority,
                requirement_status,
                created_by
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, number(v, "project_id"));
            ps.setString(2, required(v, "requirement_key"));
            ps.setString(3, required(v, "title"));
            ps.setString(4, required(v, "description"));
            ps.setString(5, enumValue(
                    v, "priority", "MEDIUM",
                    "CRITICAL", "HIGH", "MEDIUM", "LOW"
            ));
            ps.setString(6, enumValue(
                    v, "requirement_status", "DRAFT",
                    "DRAFT", "IN_REVIEW", "APPROVED",
                    "IMPLEMENTED", "VERIFIED", "REJECTED"
            ));
            ps.setLong(7, currentUserId());

            ps.executeUpdate();
        }
    }

    private void createSuite(
            Map<String, String> v
    ) throws SQLException {

        String sql = """
            INSERT INTO test_suites (
                project_id,
                name,
                description
            )
            VALUES (?, ?, ?)
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, number(v, "project_id"));
            ps.setString(2, required(v, "name"));
            ps.setString(3, v.getOrDefault("description", ""));

            ps.executeUpdate();
        }
    }

 private void createTestCase(
        Map<String, String> v
) throws SQLException {

    String insertCase = """
        INSERT INTO test_cases (
            project_id,
            suite_id,
            case_key,
            title,
            preconditions,
            expected_result,
            priority,
            case_status,
            created_by
        )
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

    String insertStep = """
        INSERT INTO test_case_steps (
            test_case_id,
            step_order,
            step_action
        )
        VALUES (?, ?, ?)
        """;

    try (Connection con = DatabaseConnection.getConnection()) {

        con.setAutoCommit(false);

        try {

            long caseId;

            try (PreparedStatement ps = con.prepareStatement(
                    insertCase,
                    Statement.RETURN_GENERATED_KEYS
            )) {

                ps.setLong(1, number(v, "project_id"));

                String suiteId =
                        v.getOrDefault("suite_id", "").trim();

                if (suiteId.isEmpty()) {
                    ps.setNull(2, Types.BIGINT);
                } else {
                    ps.setLong(2, Long.parseLong(suiteId));
                }

                ps.setString(3, required(v, "case_key"));
                ps.setString(4, required(v, "title"));
                ps.setString(5, v.getOrDefault("preconditions", ""));
                ps.setString(6, required(v, "expected_result"));

                ps.setString(7, enumValue(
                        v, "priority", "MEDIUM",
                        "CRITICAL", "HIGH", "MEDIUM", "LOW"
                ));

                ps.setString(8, enumValue(
                        v, "case_status", "DRAFT",
                        "DRAFT", "READY", "DEPRECATED"
                ));

                ps.setLong(9, currentUserId());

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {

                    if (!keys.next()) {
                        throw new SQLException("Test Case ID not generated.");
                    }

                    caseId = keys.getLong(1);
                }
            }

            String steps = v.getOrDefault("steps", "");

            String[] lines = steps.split("\\R");

            try (PreparedStatement ps =
                         con.prepareStatement(insertStep)) {

                int order = 1;

                for (String line : lines) {

                    if (line.isBlank()) continue;

                    ps.setLong(1, caseId);
                    ps.setInt(2, order++);
                    ps.setString(3, line.trim());

                    ps.addBatch();
                }

                ps.executeBatch();
            }

            con.commit();

        } catch (Exception e) {

            con.rollback();

            if (e instanceof SQLException sqlException) {
                throw sqlException;
            }

            throw new SQLException(
                    "Test Case creation failed.",
                    e
            );

        } finally {
            con.setAutoCommit(true);
        }
    }
}
    
    private void createTestRun(
            Map<String, String> v
    ) throws SQLException {

        String sql = """
            INSERT INTO test_runs (
                project_id,
                run_code,
                name,
                environment,
                run_status,
                started_by
            )
            VALUES (?, ?, ?, ?, 'PLANNED', ?)
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, number(v, "project_id"));
            ps.setString(2, required(v, "run_code"));
            ps.setString(3, required(v, "name"));
            ps.setString(4, required(v, "environment"));
            ps.setLong(5, currentUserId());

            ps.executeUpdate();
        }
    }

    private void createDefect(
            Map<String, String> v
    ) throws SQLException {

        String sql = """
            INSERT INTO defects (
                project_id,
                defect_key,
                title,
                description,
                steps_to_reproduce,
                severity,
                priority,
                defect_status,
                reported_by
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, 'NEW', ?)
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, number(v, "project_id"));
            ps.setString(2, required(v, "defect_key"));
            ps.setString(3, required(v, "title"));
            ps.setString(4, required(v, "description"));
            ps.setString(5, required(v, "steps_to_reproduce"));

            ps.setString(6, enumValue(
                    v, "severity", "MEDIUM",
                    "CRITICAL", "HIGH", "MEDIUM", "LOW"
            ));

            ps.setString(7, enumValue(
                    v, "priority", "MEDIUM",
                    "URGENT", "HIGH", "MEDIUM", "LOW"
            ));

            ps.setLong(8, currentUserId());

            ps.executeUpdate();
        }
    }

    private void createMember(
            Map<String, String> v
    ) throws SQLException {

        String sql = """
            INSERT INTO users (
                full_name,
                email,
                password_hash,
                global_role,
                account_status
            )
            VALUES (?, ?, ?, ?, 'ACTIVE')
            """;

        String hashedPassword = PasswordHasher.hash(
                required(v, "password")
        );

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, required(v, "full_name"));
            ps.setString(2, required(v, "email"));
            ps.setString(3, hashedPassword);

            ps.setString(4, enumValue(
                    v, "global_role", "TESTER",
                    "ADMIN", "PROJECT_MANAGER",
                    "SECURITY_LEAD", "DEVELOPER",
                    "TESTER", "USER"
            ));

            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Route route, long id)
            throws SQLException {

        String table;
        String primaryKey;

        switch (route) {

            case REQUIREMENTS -> {
                table = "requirements";
                primaryKey = "requirement_id";
            }

            case TEST_SUITES -> {
                table = "test_suites";
                primaryKey = "suite_id";
            }

            case TEST_CASES -> {
                table = "test_cases";
                primaryKey = "test_case_id";
            }

            case TEST_RUNS -> {
                table = "test_runs";
                primaryKey = "test_run_id";
            }

            case DEFECTS -> {
                table = "defects";
                primaryKey = "defect_id";
            }

            default -> throw new IllegalArgumentException(
                    "Delete is not supported for: " + route
            );
        }

        // Table/column values are selected exclusively
        // from the whitelist above.
        String sql = "DELETE FROM " + table
                + " WHERE " + primaryKey + " = ?";

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("Record not found.");
            }
        }
    }

    private String required(
            Map<String, String> values,
            String key
    ) {

        String value = values.get(key);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    key + " is required."
            );
        }

        return value.trim();
    }

    private long number(
            Map<String, String> values,
            String key
    ) {

        try {
            return Long.parseLong(required(values, key));

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    key + " must be a valid number."
            );
        }
    }

    private String enumValue(
            Map<String, String> values,
            String key,
            String defaultValue,
            String... allowed
    ) {

        String value = values.getOrDefault(
                key,
                defaultValue
        ).trim().toUpperCase();

        for (String item : allowed) {
            if (item.equals(value)) {
                return value;
            }
        }

        throw new IllegalArgumentException(
                "Invalid value for " + key + ": " + value
        );
    }

    private long currentUserId() {

        if (!AppSession.isLoggedIn()) {
            throw new IllegalStateException(
                    "Login is required."
            );
        }

        return AppSession.getCurrentUser().getUserId();
    }
public void updateStatus(
        Route route,
        long id,
        String status
) throws SQLException {

    String table;
    String primaryKey;
    String statusColumn;
    List<String> allowed;

    switch (route) {

        case REQUIREMENTS -> {
            table = "requirements";
            primaryKey = "requirement_id";
            statusColumn = "requirement_status";

            allowed = List.of(
                    "DRAFT",
                    "IN_REVIEW",
                    "APPROVED",
                    "IMPLEMENTED",
                    "VERIFIED",
                    "REJECTED"
            );
        }

        case TEST_CASES -> {
            table = "test_cases";
            primaryKey = "test_case_id";
            statusColumn = "case_status";

            allowed = List.of(
                    "DRAFT",
                    "READY",
                    "DEPRECATED"
            );
        }

        case DEFECTS -> {
            table = "defects";
            primaryKey = "defect_id";
            statusColumn = "defect_status";

            allowed = List.of(
                    "NEW",
                    "CONFIRMED",
                    "IN_PROGRESS",
                    "FIXED",
                    "RETEST",
                    "CLOSED",
                    "REOPENED",
                    "REJECTED"
            );
        }

        case TEAM -> {
            table = "users";
            primaryKey = "user_id";
            statusColumn = "account_status";

            allowed = List.of(
                    "ACTIVE",
                    "DISABLED"
            );
        }

        default -> throw new IllegalArgumentException(
                "Status update is not supported."
        );
    }

    if (!allowed.contains(status)) {
        throw new IllegalArgumentException(
                "Invalid status."
        );
    }

    String sql = "UPDATE " + table +
            " SET " + statusColumn +
            " = ? WHERE " + primaryKey + " = ?";

    try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
    ) {

        ps.setString(1, status);
        ps.setLong(2, id);

        if (ps.executeUpdate() == 0) {
            throw new SQLException("Record not found.");
        }
    }
}
}
