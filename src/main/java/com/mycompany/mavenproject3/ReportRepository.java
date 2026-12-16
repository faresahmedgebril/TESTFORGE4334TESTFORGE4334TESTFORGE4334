
package com.mycompany.mavenproject3;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ReportRepository {

    private static final String URL =
            "jdbc:mysql://localhost:3307/testforge_db"
            + "?useSSL=false"
            + "&serverTimezone=UTC"
            + "&allowPublicKeyRetrieval=true";

    private static final String USER = "root";
    private static final String PASSWORD = "";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public ReportData getReport() throws SQLException {

        String sql = """
            SELECT
                (SELECT COUNT(*) FROM test_cases) AS total_test_cases,
                (SELECT COUNT(*) FROM test_runs) AS total_test_runs,
                (SELECT COUNT(*) FROM test_results) AS total_executions,

                (SELECT COUNT(*) FROM test_results
                 WHERE execution_status = 'PASS') AS passed,

                (SELECT COUNT(*) FROM test_results
                 WHERE execution_status = 'FAIL') AS failed,

                (SELECT COUNT(*) FROM test_results
                 WHERE execution_status = 'BLOCKED') AS blocked,

                (SELECT COUNT(*) FROM defects) AS total_defects,

                (SELECT COUNT(*) FROM defects
                 WHERE status IN (
                     'NEW', 'OPEN', 'IN_PROGRESS',
                     'REOPENED', 'RETEST'
                 )) AS open_defects
            """;

        try (
            Connection connection = getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            if (result.next()) {
                return new ReportData(
                    result.getInt("total_test_cases"),
                    result.getInt("total_test_runs"),
                    result.getInt("total_executions"),
                    result.getInt("passed"),
                    result.getInt("failed"),
                    result.getInt("blocked"),
                    result.getInt("total_defects"),
                    result.getInt("open_defects")
                );
            }
        }

        return new ReportData(0, 0, 0, 0, 0, 0, 0, 0);
    }

    // Report data container
    public static class ReportData {

        private final int totalTestCases;
        private final int totalTestRuns;
        private final int totalExecutions;
        private final int passed;
        private final int failed;
        private final int blocked;
        private final int totalDefects;
        private final int openDefects;

        public ReportData(
                int totalTestCases,
                int totalTestRuns,
                int totalExecutions,
                int passed,
                int failed,
                int blocked,
                int totalDefects,
                int openDefects) {

            this.totalTestCases = totalTestCases;
            this.totalTestRuns = totalTestRuns;
            this.totalExecutions = totalExecutions;
            this.passed = passed;
            this.failed = failed;
            this.blocked = blocked;
            this.totalDefects = totalDefects;
            this.openDefects = openDefects;
        }

        ReportData(DashboardSummary summary, double coverage, Map<String, Long> defects, List<TrendPoint> trends) {
            throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        }

        public int getTotalTestCases() {
            return totalTestCases;
        }

        public int getTotalTestRuns() {
            return totalTestRuns;
        }

        public int getTotalExecutions() {
            return totalExecutions;
        }

        public int getPassed() {
            return passed;
        }

        public int getFailed() {
            return failed;
        }

        public int getBlocked() {
            return blocked;
        }

        public int getTotalDefects() {
            return totalDefects;
        }

        public int getOpenDefects() {
            return openDefects;
        }
    }
}
