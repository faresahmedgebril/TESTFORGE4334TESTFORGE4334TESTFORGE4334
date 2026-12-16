package com.mycompany.mavenproject3;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = Objects.requireNonNull(projectService, "Project service is required.");
    }

    public List<Project> getProjects(String searchText) throws SQLException {
        String query = searchText == null ? "" : searchText.trim();
        List<Project> result = query.isEmpty()
                ? projectService.getAll()
                : projectService.search(query);
        return new ArrayList<>(result);
    }

    public void createProject(String name, String description) throws SQLException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Project name is required.");
        }
        projectService.create(name.trim(), description == null ? "" : description.trim());
    }

    public void changeProjectStatus(long projectId, ProjectStatus newStatus) throws SQLException {
        if (projectId <= 0) {
            throw new IllegalArgumentException("Project ID must be positive.");
        }
        projectService.changeStatus(projectId, Objects.requireNonNull(newStatus, "Project status is required."));
    }

    public boolean undo() throws SQLException {
        return projectService.undo();
    }

    public List<Project> getProjectsByDefects() throws SQLException {
        return new ArrayList<>(projectService.sortByDefects());
    }
}
