/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import java.time.LocalDateTime;

public class Project {

    private long projectId;
    private String projectKey;
    private String name;
    private String description;
    private ProjectStatus status;
    private int testCaseCount;
    private int openDefectCount;
    private LocalDateTime updatedAt;

    public Project(
            long projectId,
            String projectKey,
            String name,
            String description,
            ProjectStatus status,
            int testCaseCount,
            int openDefectCount,
            LocalDateTime updatedAt
    ) {
        this.projectId = projectId;
        this.projectKey = projectKey;
        this.name = name;
        this.description = description;
        this.status = status;
        this.testCaseCount = testCaseCount;
        this.openDefectCount = openDefectCount;
        this.updatedAt = updatedAt;
    }

    public long getProjectId() {
        return projectId;
    }

    public String getProjectKey() {
        return projectKey;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public int getTestCaseCount() {
        return testCaseCount;
    }

    public int getOpenDefectCount() {
        return openDefectCount;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}