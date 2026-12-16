/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;



import com.mycompany.mavenproject3.ReportRepository.ReportData;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class JdbcReportRepository extends ReportRepository {

    private final JdbcDashboardRepository dashboard =
            new JdbcDashboardRepository();

    @Override
    public ReportData getReport() throws SQLException {

        DashboardSummary summary =
                dashboard.getSummary();

        double coverage = getRequirementCoverage();

        Map<String, Long> defects = getDefectsBySeverity();

        List<TrendPoint> trends = getTrends();

        return new ReportData(
                summary,
                coverage,
                defects,
                trends
        );
    }

    private double getRequirementCoverage()
            throws SQLException {

        String sql = """
            SELECT
                COUNT(DISTINCT r.requirement_id) AS total,
                COUNT(DISTINCT rtc.requirement_id) AS covered

            FROM requirements r

            LEFT JOIN requirement_test_cases rtc
              ON rtc.requirement_id = r.requirement_id
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            if (rs.next()) {

                long total = rs.getLong("total");
                long covered = rs.getLong("covered");

                return total == 0
                        ? 0
                        : covered * 100.0 / total;
            }
        }

        return 0;
    }

    private Map<String, Long> getDefectsBySeverity()
            throws SQLException {

        Map<String, Long> result = new LinkedHashMap<>();

        String sql = """
            SELECT
                severity,
                COUNT(*) AS total

            FROM defects

            WHERE defect_status NOT IN (
                'CLOSED',
                'REJECTED'
            )

            GROUP BY severity
            ORDER BY FIELD(
                severity,
                'CRITICAL',
                'HIGH',
                'MEDIUM',
                'LOW'
            )
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                result.put(
                        rs.getString("severity"),
                        rs.getLong("total")
                );
            }
        }

        return result;
    }

    private List<TrendPoint> getTrends()
            throws SQLException {

        List<TrendPoint> result = new ArrayList<>();

        String sql = """
            SELECT
                DATE(rc.executed_at) AS execution_date,

                SUM(rc.result = 'PASS') AS passed,

                SUM(rc.result = 'FAIL') AS failed

            FROM test_run_cases rc

            WHERE rc.executed_at >= DATE_SUB(
                CURRENT_DATE,
                INTERVAL 30 DAY
            )

            AND rc.result IN ('PASS','FAIL')

            GROUP BY DATE(rc.executed_at)

            ORDER BY execution_date
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                result.add(new TrendPoint(
                        rs.getDate("execution_date").toLocalDate(),
                        rs.getLong("passed"),
                        rs.getLong("failed")
                ));
            }
        }

        return result;
    }
}