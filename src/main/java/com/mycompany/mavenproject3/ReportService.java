package com.mycompany.mavenproject3;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class ReportService {

    private final ReportRepository repository;

    public ReportService(ReportRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Report repository is required.");
    }

    public List<Map<String, Object>> getProjectExecutionSummary() throws SQLException {
        return repository.getProjectExecutionSummary();
    }

    public List<Map<String, Object>> getOpenDefectsBySeverity() throws SQLException {
        return repository.getOpenDefectsBySeverity();
    }

    public List<Map<String, Object>> getRecentRuns() throws SQLException {
        return repository.getRecentRuns();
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

        long executed = passed + failed + blocked;
        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("projects", rows.size());
        overview.put("totalCases", totalCases);
        overview.put("passed", passed);
        overview.put("failed", failed);
        overview.put("blocked", blocked);
        overview.put("notRun", notRun);
        overview.put("passRate", executed == 0 ? 0.0 : passed * 100.0 / executed);
        return overview;
    }

    public List<Map<String, Object>> getProjectReports() throws SQLException {
        return getProjectExecutionSummary();
    }

    public List<Map<String, Object>> getDefectSeveritySummary() throws SQLException {
        return getOpenDefectsBySeverity();
    }

    public List<Map<String, Object>> searchReports(String query) throws SQLException {
        String value = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Map<String, Object>> filtered = new ArrayList<>();
        for (Map<String, Object> row : getProjectExecutionSummary()) {
            if (value.isEmpty() || row.toString().toLowerCase(Locale.ROOT).contains(value)) {
                filtered.add(row);
            }
        }
        return filtered;
    }

    private long number(Map<String, Object> row, String... keys) {
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            String normalized = normalize(entry.getKey());
            for (String key : keys) {
                if (normalized.equals(normalize(key)) && entry.getValue() instanceof Number number) {
                    return number.longValue();
                }
            }
        }
        return 0L;
    }

    private String normalize(String value) {
        return value == null ? "" : value.replaceAll("[^A-Za-z0-9]", "").toLowerCase(Locale.ROOT);
    }
}
