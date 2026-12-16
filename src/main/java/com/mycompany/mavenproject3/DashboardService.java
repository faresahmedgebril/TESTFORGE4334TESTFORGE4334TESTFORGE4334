/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import java.sql.SQLException;

public class DashboardService {

    private final DashboardRepository repository;

    public DashboardService(DashboardRepository repository) {
        this.repository = repository;
    }

    public DashboardSummary getSummary() throws SQLException {

        DashboardSummary data = repository.getSummary();

        CircularQueue<ActivityItem> recent =
                new CircularQueue<>(8);

        for (ActivityItem activity : data.activities()) {
            recent.enqueue(activity);
        }

        return new DashboardSummary(
                data.totalCases(),
                data.passed(),
                data.failed(),
                data.blocked(),
                data.notRun(),
                data.passRate(),
                recent.toList()
        );
    }
}