/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;



import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class TestRunService {

    private final TestRunRepository repository;

    public TestRunService(TestRunRepository repository) {
        this.repository = repository;
    }

    public List<Map<String, Object>> getCases(long runId)
            throws SQLException {

        return repository.findRunCases(runId);
    }

    public List<Map<String, Object>> getAvailableCases(long runId)
            throws SQLException {

        return repository.findAvailableCases(runId);
    }

    public void addCase(long runId, long testCaseId)
            throws SQLException {

        repository.addCase(runId, testCaseId);
    }

    public void execute(
            long runCaseId,
            String result,
            String actualResult,
            String notes
    ) throws SQLException {

        if (!AppSession.isLoggedIn()) {
            throw new IllegalStateException("Login required.");
        }

        repository.updateResult(
                runCaseId,
                result,
                actualResult,
                notes,
                AppSession.getCurrentUser().getUserId()
        );
    }

    public void start(long runId) throws SQLException {
        repository.startRun(runId);
    }

    public void finish(long runId) throws SQLException {
        repository.completeRun(runId);
    }
}