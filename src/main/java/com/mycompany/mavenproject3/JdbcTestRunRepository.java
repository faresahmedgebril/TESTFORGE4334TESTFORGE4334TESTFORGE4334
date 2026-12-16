/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import java.sql.*;
import java.util.*;

public class JdbcTestRunRepository
        implements TestRunRepository {

    @Override
    public List<Map<String, Object>> findRunCases(long runId)
            throws SQLException {

        String sql = """
            SELECT
                rc.run_case_id AS id,
                tc.case_key AS `Test Case`,
                tc.title AS `Title`,
                tc.priority AS `Priority`,
                rc.result AS `Result`,
                rc.actual_result AS `Actual Result`,
                rc.execution_notes AS `Notes`,
                assigned.full_name AS `Assigned To`,
                executed.full_name AS `Executed By`,
                rc.executed_at AS `Executed At`

            FROM test_run_cases rc

            JOIN test_cases tc
                ON tc.test_case_id = rc.test_case_id

            LEFT JOIN users assigned
                ON assigned.user_id = rc.assigned_to

            LEFT JOIN users executed
                ON executed.user_id = rc.executed_by

            WHERE rc.test_run_id = ?

            ORDER BY rc.run_case_id
            """;

        return queryRows(sql, runId);
    }

    @Override
    public List<Map<String, Object>> findAvailableCases(long runId)
            throws SQLException {

        String sql = """
            SELECT
                tc.test_case_id AS id,
                tc.case_key AS `Test Case`,
                tc.title AS `Title`,
                tc.priority AS `Priority`,
                tc.case_status AS `Definition Status`

            FROM test_cases tc

            JOIN test_runs tr
                ON tr.project_id = tc.project_id

            WHERE tr.test_run_id = ?

            AND NOT EXISTS (
                SELECT 1
                FROM test_run_cases rc
                WHERE rc.test_run_id = tr.test_run_id
                AND rc.test_case_id = tc.test_case_id
            )

            AND tc.case_status <> 'DEPRECATED'

            ORDER BY tc.case_key
            """;

        return queryRows(sql, runId);
    }

    private List<Map<String, Object>> queryRows(
            String sql,
            long id
    ) throws SQLException {

        List<Map<String, Object>> rows = new ArrayList<>();

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                ResultSetMetaData metadata = rs.getMetaData();

                int count = metadata.getColumnCount();

                while (rs.next()) {

                    Map<String, Object> row =
                            new LinkedHashMap<>();

                    for (int i = 1; i <= count; i++) {

                        row.put(
                                metadata.getColumnLabel(i),
                                rs.getObject(i)
                        );
                    }

                    rows.add(row);
                }
            }
        }

        return rows;
    }

    @Override
    public void addCase(
            long runId,
            long testCaseId
    ) throws SQLException {

        String sql = """
            INSERT INTO test_run_cases (
                test_run_id,
                test_case_id,
                result
            )

            SELECT
                tr.test_run_id,
                tc.test_case_id,
                'NOT_RUN'

            FROM test_runs tr

            JOIN test_cases tc
                ON tc.project_id = tr.project_id

            WHERE tr.test_run_id = ?
            AND tc.test_case_id = ?

            AND NOT EXISTS (
                SELECT 1
                FROM test_run_cases old
                WHERE old.test_run_id = tr.test_run_id
                AND old.test_case_id = tc.test_case_id
            )
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, runId);
            ps.setLong(2, testCaseId);

            if (ps.executeUpdate() == 0) {

                throw new SQLException(
                        "Test Case is invalid, already assigned, " +
                        "or belongs to another project."
                );
            }
        }
    }

    @Override
    public void updateResult(
            long runCaseId,
            String result,
            String actualResult,
            String notes,
            long executedBy
    ) throws SQLException {

        if (!List.of(
                "PASS",
                "FAIL",
                "BLOCKED"
        ).contains(result)) {

            throw new IllegalArgumentException(
                    "Invalid execution result."
            );
        }

        String sql = """
            UPDATE test_run_cases

            SET result = ?,
                actual_result = ?,
                execution_notes = ?,
                executed_by = ?,
                executed_at = CURRENT_TIMESTAMP

            WHERE run_case_id = ?
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, result);
            ps.setString(2, actualResult);
            ps.setString(3, notes);
            ps.setLong(4, executedBy);
            ps.setLong(5, runCaseId);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("Test Run Case not found.");
            }
        }
    }

    @Override
    public void startRun(long runId) throws SQLException {

        String sql = """
            UPDATE test_runs

            SET run_status = 'IN_PROGRESS',
                started_at = COALESCE(
                    started_at,
                    CURRENT_TIMESTAMP
                )

            WHERE test_run_id = ?
            AND run_status IN ('PLANNED','IN_PROGRESS')
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, runId);

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                        "Run cannot be started in its current state."
                );
            }
        }
    }

    @Override
    public void completeRun(long runId) throws SQLException {

        String sql = """
            UPDATE test_runs

            SET run_status = 'COMPLETED',
                completed_at = CURRENT_TIMESTAMP

            WHERE test_run_id = ?
            AND run_status IN ('IN_PROGRESS','PLANNED')
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, runId);

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                        "Run cannot be completed."
                );
            }
        }
    }
}