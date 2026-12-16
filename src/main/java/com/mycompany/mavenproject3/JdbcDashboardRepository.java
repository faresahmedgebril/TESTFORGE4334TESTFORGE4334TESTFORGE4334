package com.mycompany.mavenproject3;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class JdbcDashboardRepository implements DashboardRepository {

    @Override
    public DashboardSummary getSummary() throws SQLException {
        String totalsSql = """
                SELECT
                    COUNT(*) AS total_cases,
                    COALESCE(SUM(CASE WHEN result = 'PASS' THEN 1 ELSE 0 END), 0) AS passed,
                    COALESCE(SUM(CASE WHEN result = 'FAIL' THEN 1 ELSE 0 END), 0) AS failed,
                    COALESCE(SUM(CASE WHEN result = 'BLOCKED' THEN 1 ELSE 0 END), 0) AS blocked,
                    COALESCE(SUM(CASE WHEN result = 'NOT_RUN' THEN 1 ELSE 0 END), 0) AS not_run
                FROM test_run_cases
                """;

        long total;
        long passed;
        long failed;
        long blocked;
        long notRun;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(totalsSql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            total = result.getLong("total_cases");
            passed = result.getLong("passed");
            failed = result.getLong("failed");
            blocked = result.getLong("blocked");
            notRun = result.getLong("not_run");
        }

        List<ActivityItem> activities = loadRecentActivities();
        long executed = passed + failed + blocked;
        double passRate = executed == 0 ? 0.0 : passed * 100.0 / executed;

        return new DashboardSummary(total, passed, failed, blocked, notRun, passRate, activities);
    }

    private List<ActivityItem> loadRecentActivities() throws SQLException {
        String sql = """
                SELECT
                    a.action,
                    a.entity_type,
                    COALESCE(a.details, '') AS details,
                    COALESCE(u.full_name, 'System') AS user_name,
                    a.created_at
                FROM audit_logs a
                LEFT JOIN users u ON u.user_id = a.user_id
                ORDER BY a.created_at DESC, a.audit_id DESC
                LIMIT 8
                """;

        List<ActivityItem> activities = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                Timestamp timestamp = result.getTimestamp("created_at");
                activities.add(new ActivityItem(
                        result.getString("action"),
                        result.getString("entity_type"),
                        result.getString("details"),
                        result.getString("user_name"),
                        timestamp == null ? null : timestamp.toLocalDateTime()
                ));
            }
        }
        return activities;
    }
}
