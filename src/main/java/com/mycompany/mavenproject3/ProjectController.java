/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

public class ProjectController {

    private final Object projectService;
    private final Deque<UndoEntry> undoHistory = new ArrayDeque<>();

    public ProjectController(Object projectService) {
        if (projectService == null) throw new IllegalArgumentException("Project service cannot be null.");
        this.projectService = projectService;
    }

    @SuppressWarnings("unchecked")
    public List<Project> getProjects(String searchText) throws SQLException {
        String query = searchText == null ? "" : searchText.trim();
        Object result = ServiceAccess.invokeOptional(
                projectService,
                new String[]{"getProjects", "searchProjects", "findProjects", "listProjects"},
                query
        );

        if (result == ServiceAccess.NOT_FOUND) {
            result = ServiceAccess.invokeOptional(
                    projectService,
                    new String[]{"getAllProjects", "findAllProjects", "getProjects", "findAll", "listAll"}
            );
        }

        List<Project> projects = new ArrayList<>();
        for (Object item : ServiceAccess.asList(result)) {
            if (item instanceof Project project) {
                if (query.isEmpty() || matches(project, query)) projects.add(project);
            }
        }
        return projects;
    }

    public void createProject(String name, String description) throws SQLException {
        String cleanName = name == null ? "" : name.trim();
        String cleanDescription = description == null ? "" : description.trim();
        if (cleanName.isEmpty()) throw new SQLException("Project name is required.");

        Object result = ServiceAccess.invokeOptional(
                projectService,
                new String[]{"createProject", "addProject", "saveProject"},
                cleanName,
                cleanDescription
        );

        if (result == ServiceAccess.NOT_FOUND) {
            throw new SQLException("ProjectService must provide createProject(name, description) or addProject(name, description).");
        }

    }

    public void changeProjectStatus(long projectId, ProjectStatus newStatus) throws SQLException {
        if (newStatus == null) throw new SQLException("Project status is required.");

        Project project = findProject(projectId);
        ProjectStatus oldStatus = project == null ? null : project.getStatus();

        Object result = ServiceAccess.invokeOptional(
                projectService,
                new String[]{"changeProjectStatus", "updateProjectStatus", "setProjectStatus", "changeStatus"},
                projectId,
                newStatus
        );

        if (result == ServiceAccess.NOT_FOUND) {
            result = ServiceAccess.invokeOptional(
                    projectService,
                    new String[]{"changeProjectStatus", "updateProjectStatus", "setProjectStatus", "changeStatus"},
                    projectId,
                    newStatus.name()
            );
        }

        if (result == ServiceAccess.NOT_FOUND) {
            throw new SQLException("ProjectService must provide a project-status update method accepting project ID and status.");
        }

        if (oldStatus != null && oldStatus != newStatus) {
            undoHistory.push(new UndoEntry(projectId, oldStatus, false));
        }
    }

    public boolean undo() throws SQLException {
        Object result = ServiceAccess.invokeOptional(
                projectService,
                new String[]{"undo", "undoLastOperation", "undoLastChange"}
        );

        if (result != ServiceAccess.NOT_FOUND) {
            return result instanceof Boolean value ? value : true;
        }

        if (undoHistory.isEmpty()) return false;

        UndoEntry entry = undoHistory.pop();
        if (entry.created) {
            return false;
        }

        Object restored = ServiceAccess.invokeOptional(
                projectService,
                new String[]{"changeProjectStatus", "updateProjectStatus", "setProjectStatus", "changeStatus"},
                entry.projectId,
                entry.previousStatus
        );

        if (restored == ServiceAccess.NOT_FOUND) {
            restored = ServiceAccess.invokeOptional(
                    projectService,
                    new String[]{"changeProjectStatus", "updateProjectStatus", "setProjectStatus", "changeStatus"},
                    entry.projectId,
                    entry.previousStatus.name()
            );
        }

        if (restored == ServiceAccess.NOT_FOUND) {
            undoHistory.push(entry);
            throw new SQLException("The project service does not support restoring a previous project status.");
        }

        return true;
    }

    public List<Project> getProjectsByDefects() throws SQLException {
        Object result = ServiceAccess.invokeOptional(
                projectService,
                new String[]{"getProjectsByDefects", "getProjectsOrderedByDefects", "findProjectsByOpenDefects"}
        );

        if (result != ServiceAccess.NOT_FOUND) {
            List<Project> projects = new ArrayList<>();
            for (Object item : ServiceAccess.asList(result)) {
                if (item instanceof Project project) projects.add(project);
            }
            return projects;
        }

        List<Project> projects = getProjects("");
        projects.sort(Comparator.comparingInt(Project::getOpenDefectCount).reversed());
        return projects;
    }

    private Project findProject(long projectId) throws SQLException {
        for (Project project : getProjects("")) {
            if (project.getProjectId() == projectId) return project;
        }
        return null;
    }

    private boolean matches(Project project, String query) {
        String value = query.toLowerCase();
        return safe(project.getName()).contains(value)
                || safe(project.getProjectKey()).contains(value)
                || safe(project.getDescription()).contains(value);
    }

    private String safe(String value) {
        return value == null ? "" : value.toLowerCase();
    }

    private static final class UndoEntry {
        private final long projectId;
        private final ProjectStatus previousStatus;
        private final boolean created;

        private UndoEntry(long projectId, ProjectStatus previousStatus, boolean created) {
            this.projectId = projectId;
            this.previousStatus = previousStatus;
            this.created = created;
        }
    }
}
