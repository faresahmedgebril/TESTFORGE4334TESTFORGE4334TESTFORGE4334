package com.mycompany.mavenproject3;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface ReportRepository {

    List<Map<String, Object>> getProjectExecutionSummary() throws SQLException;

    List<Map<String, Object>> getOpenDefectsBySeverity() throws SQLException;

    List<Map<String, Object>> getRecentRuns() throws SQLException;
}
