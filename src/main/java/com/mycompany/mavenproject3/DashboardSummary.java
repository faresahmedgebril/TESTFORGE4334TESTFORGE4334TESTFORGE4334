/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import java.util.List;

public record DashboardSummary(
        long totalCases,
        long passed,
        long failed,
        long blocked,
        long notRun,
        double passRate,
        List<ActivityItem> activities
) {
}