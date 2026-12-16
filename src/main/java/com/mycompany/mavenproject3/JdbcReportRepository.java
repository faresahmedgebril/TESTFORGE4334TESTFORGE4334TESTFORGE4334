package com.mycompany.mavenproject3;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JdbcReportRepository implements ReportRepository {

    @Override
    public List<Map<String, Object>> getProjectExecutionSummary() throws SQLException {
        String sql = """
                SELECT
                    p.project_id,
                    p.name AS projectName,
                    p.project_key AS projectKey,
                    COUNT(rc.run_case_id) AS totalRunCases,
                    COALESCE(SUM(CASE WHEN rc.result IN ('PASS','FAIL','BLOCKED') THEN 1 ELSE 0 END), 0) AS totalExecuted,
                    COALESCE(SUM(CASE WHEN rc.result = 'PASS' THEN 1 ELSE 0 END), 0) AS passed,
                    COALESCE(SUM(CASE WHEN rc.result = 'FAIL' THEN 1 ELSE 0 END), 0) AS failed,
                    COALESCE(SUM(CASE WHEN rc.result = 'BLOCKED' THEN 1 ELSE 0 END), 0) AS blocked,
                    COALESCE(SUM(CASE WHEN rc.result = 'NOT_RUN' THEN 1 ELSE 0 END), 0) AS notRun,
                    CASE
                        WHEN SUM(CASE WHEN rc.result IN ('PASS','FAIL','BLOCKED') THEN 1 ELSE 0 END) = 0 THEN 0
                        ELSE SUM(CASE WHEN rc.result = 'PASS' THEN 1 ELSE 0 END) * 100.0
                             / SUM(CASE WHEN rc.result IN ('PASS','FAIL','BLOCKED') THEN 1 ELSE 0 END)
                    END AS passRate
                FROM projects p
                LEFT JOIN test_runs tr ON tr.project_id = p.project_id
                LEFT JOIN test_run_cases rc ON rc.test_run_id = tr.test_run_id
                GROUP BY p.project_id, p.name, p.project_key
                ORDER BY p.name
                """;
        return query(sql);
    }

    @Override
    public List<Map<String, Object>> getOpenDefectsBySeverity() throws SQLException {
        String sql = """
                SELECT
                    p.name AS projectName,
                    d.severity,
                    COUNT(*) AS openCount
                FROM defects d
                JOIN projects p ON p.project_id = d.project_id
                WHERE d.defect_status NOT IN ('CLOSED','REJECTED')
                GROUP BY p.project_id, p.name, d.severity
                ORDER BY p.name,
                    FIELD(d.severity, 'CRITICAL','HIGH','MEDIUM','LOW')
                """;
        return query(sql);
    }

    @Override
    public List<Map<String, Object>> getRecentRuns() throws SQLException {
        String sql = """
                SELECT
                    tr.run_code AS runCode,
                    tr.name AS name,
                    p.name AS projectName,
                    tr.environment AS environment,
                    tr.build_version AS buildVersion,
                    tr.run_status AS status,
                    tr.started_at AS startedAt,
                    tr.created_at AS createdAt
                FROM test_runs tr
                JOIN projects p ON p.project_id = tr.project_id
                ORDER BY tr.created_at DESC
                LIMIT 20
                """;
        return query(sql);
    }

    private List<Map<String, Object>> query(String sql) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            ResultSetMetaData metadata = result.getMetaData();
            int count = metadata.getColumnCount();

            while (result.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int index = 1; index <= count; index++) {
                    row.put(metadata.getColumnLabel(index), result.getObject(index));
                }
                rows.add(row);
            }
        }
        return rows;
    }
}
