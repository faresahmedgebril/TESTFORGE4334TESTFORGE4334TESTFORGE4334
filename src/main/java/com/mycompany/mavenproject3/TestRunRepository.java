/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface TestRunRepository {

    List<Map<String, Object>> findRunCases(long runId)
            throws SQLException;

    List<Map<String, Object>> findAvailableCases(long runId)
            throws SQLException;

    void addCase(long runId, long testCaseId)
            throws SQLException;

    void updateResult(
            long runCaseId,
            String result,
            String actualResult,
            String notes,
            long executedBy
    ) throws SQLException;

    void startRun(long runId) throws SQLException;

    void completeRun(long runId) throws SQLException;
}