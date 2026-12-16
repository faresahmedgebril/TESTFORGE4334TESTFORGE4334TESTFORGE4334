/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportService {

    private final Object reportRepository;

    public ReportService(Object reportRepository) {
        if (reportRepository == null) throw new IllegalArgumentException("Report repository cannot be null.");
        this.reportRepository = reportRepository;
    }

    public List<Map<String, Object>> getProjectExecutionSummary() throws SQLException {
        return loadRows(
                new String[]{"getProjectExecutionSummary", "findProjectExecutionSummary", "getExecutionSummary", "getProjectSummaries", "getProjectReports"}
        );
    }

    public List<Map<String, Object>> getOpenDefectsBySeverity() throws SQLException {
        return loadRows(
                new String[]{"getOpenDefectsBySeverity", "findOpenDefectsBySeverity", "getDefectsBySeverity", "getSeveritySummary"}
        );
    }

    public List<Map<String, Object>> getRecentRuns() throws SQLException {
        return loadRows(
                new String[]{"getRecentRuns", "findRecentRuns", "getTestRuns", "getLatestTestRuns"}
        );
    }

    public Map<String, Object> getOverview() throws SQLException {
        List<Map<String, Object>> rows = getProjectExecutionSummary();
        long totalCases = 0;
        long passed = 0;
        long failed = 0;
        long blocked = 0;
        long notRun = 0;

        for (Map<String, Object> row : rows) {
            totalCases += number(row, "totalRunCases", "totalCases", "total_run_cases");
            passed += number(row, "passed", "passCount");
            failed += number(row, "failed", "failCount");
            blocked += number(row, "blocked", "blockedCount");
            notRun += number(row, "notRun", "not_run", "notRunCount");
        }

        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("projects", rows.size());
        overview.put("totalCases", totalCases);
        overview.put("passed", passed);
        overview.put("failed", failed);
        overview.put("blocked", blocked);
        overview.put("notRun", notRun);
        long executed = passed + failed + blocked;
        overview.put("passRate", executed == 0 ? 0.0 : (passed * 100.0 / executed));
        return overview;
    }

    public List<Map<String, Object>> getProjectReports() throws SQLException {
        return getProjectExecutionSummary();
    }

    public List<Map<String, Object>> getDefectSeveritySummary() throws SQLException {
        return getOpenDefectsBySeverity();
    }

    public List<Map<String, Object>> searchReports(String query) throws SQLException {
        String value = query == null ? "" : query.trim().toLowerCase();
        List<Map<String, Object>> filtered = new ArrayList<>();
        for (Map<String, Object> row : getProjectExecutionSummary()) {
            if (value.isEmpty() || row.toString().toLowerCase().contains(value)) filtered.add(row);
        }
        return filtered;
    }

    private List<Map<String, Object>> loadRows(String[] methodNames) throws SQLException {
        Object result = ServiceAccess.invokeOptional(reportRepository, methodNames);
        if (result == ServiceAccess.NOT_FOUND) return List.of();

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Object item : ServiceAccess.asList(result)) {
            rows.add(ServiceAccess.toMap(item));
        }
        return rows;
    }

    private long number(Map<String, Object> row, String... keys) {
        for (String key : keys) {
            Object value = findValue(row, key);
            if (value != null) return ServiceAccess.longValue(value);
        }
        return 0L;
    }

    private Object findValue(Map<String, Object> row, String key) {
        String normalized = ServiceAccess.normalize(key);
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            if (ServiceAccess.normalize(entry.getKey()).equals(normalized)) return entry.getValue();
        }
        return null;
    }
}

