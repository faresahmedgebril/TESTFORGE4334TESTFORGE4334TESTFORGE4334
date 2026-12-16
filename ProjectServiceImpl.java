/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;



import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ProjectServiceImpl implements ProjectService {

    @FunctionalInterface
    private interface UndoAction {
        void execute() throws SQLException;
    }

    private final ProjectRepository repository;

    private final DoublyLinkedList<Project> projectList =
            new DoublyLinkedList<>();

    private final CustomHashTable<Long, Project> projectIndex =
            new CustomHashTable<>();

    private final CustomStack<UndoAction> undoStack =
            new CustomStack<>();

    public ProjectServiceImpl(ProjectRepository repository) {
        this.repository = repository;
    }

    private void rebuildCache() throws SQLException {

        projectList.clear();
        projectIndex.clear();

        for (Project project : repository.findAll()) {

            projectList.addLast(project);

            projectIndex.put(
                    project.getProjectId(),
                    project
            );
        }
    }

    @Override
    public List<Project> getAll() throws SQLException {

        rebuildCache();

        return projectList.toList();
    }

    @Override
    public List<Project> search(String query)
            throws SQLException {

        if (projectList.size() == 0) {
            rebuildCache();
        }

        if (query == null || query.isBlank()) {
            return projectList.toList();
        }

        String value = query.trim().toLowerCase();

        try {

            long id = Long.parseLong(value);

            Project project = projectIndex.get(id);

            return project == null
                    ? new ArrayList<>()
                    : new ArrayList<>(List.of(project));

        } catch (NumberFormatException ignored) {
            // Continue with partial name search.
        }

        List<Project> result = new ArrayList<>();

        for (Project project : projectList.toList()) {

            if (
                    project.getName().toLowerCase().contains(value)
                    || project.getProjectKey().toLowerCase().contains(value)
            ) {
                result.add(project);
            }
        }

        return result;
    }

    @Override
    public Project create(
            String name,
            String description
    ) throws SQLException {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Project name is required."
            );
        }

        if (!AppSession.isLoggedIn()) {
            throw new IllegalStateException(
                    "You must sign in first."
            );
        }

        String projectKey = "PRJ-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();

        Project project = repository.create(
                projectKey,
                name.trim(),
                description == null ? "" : description.trim(),
                ProjectStatus.ACTIVE.name(),
                AppSession.getCurrentUser().getUserId()
        );

        undoStack.push(() -> {
            repository.delete(project.getProjectId());
        });

        rebuildCache();

        return project;
    }

    @Override
    public void changeStatus(
            long id,
            ProjectStatus newStatus
    ) throws SQLException {

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Status is required."
            );
        }

        Project oldProject = repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Project not found."
                        )
                );

        ProjectStatus oldStatus = oldProject.getStatus();

        repository.updateStatus(id, newStatus.name());

        undoStack.push(() -> {
            repository.updateStatus(id, oldStatus.name());
        });

        rebuildCache();
    }

    @Override
    public List<Project> sortByDefects() throws SQLException {

        MaxHeap<Project> heap = new MaxHeap<>(
                (a, b) -> Integer.compare(
                        a.getOpenDefectCount(),
                        b.getOpenDefectCount()
                )
        );

        for (Project project : getAll()) {
            heap.offer(project);
        }

        List<Project> result = new ArrayList<>();

        while (!heap.isEmpty()) {
            result.add(heap.poll());
        }

        return result;
    }

    @Override
    public boolean undo() throws SQLException {

        UndoAction action = undoStack.pop();

        if (action == null) {
            return false;
        }

        action.execute();

        rebuildCache();

        return true;
    }
}