package com.mycompany.mavenproject3;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public class ProjectServiceImpl implements ProjectService {

    @FunctionalInterface
    private interface UndoAction {
        void execute() throws SQLException;
    }

    private final ProjectRepository repository;
    private final DoublyLinkedList<Project> projectList = new DoublyLinkedList<>();
    private final CustomHashTable<Long, Project> projectIndex = new CustomHashTable<>();
    private final CustomStack<UndoAction> undoStack = new CustomStack<>();

    public ProjectServiceImpl(ProjectRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Project repository is required.");
    }

    private void rebuildCache() throws SQLException {
        projectList.clear();
        projectIndex.clear();

        for (Project project : repository.findAll()) {
            projectList.addLast(project);
            projectIndex.put(project.getProjectId(), project);
        }
    }

    @Override
    public List<Project> getAll() throws SQLException {
        rebuildCache();
        return projectList.toList();
    }

    @Override
    public List<Project> search(String query) throws SQLException {
        if (projectList.isEmpty()) {
            rebuildCache();
        }

        if (query == null || query.isBlank()) {
            return projectList.toList();
        }

        String value = query.trim().toLowerCase(Locale.ROOT);
        try {
            long id = Long.parseLong(value);
            Project project = projectIndex.get(id);
            return project == null ? new ArrayList<>() : new ArrayList<>(List.of(project));
        } catch (NumberFormatException ignored) {
            // Continue with a name/key search.
        }

        List<Project> result = new ArrayList<>();
        for (Project project : projectList.toList()) {
            String name = safe(project.getName()).toLowerCase(Locale.ROOT);
            String key = safe(project.getProjectKey()).toLowerCase(Locale.ROOT);
            if (name.contains(value) || key.contains(value)) {
                result.add(project);
            }
        }
        return result;
    }

    @Override
    public Project create(String name, String description) throws SQLException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Project name is required.");
        }
        if (!AppSession.isLoggedIn()) {
            throw new IllegalStateException("You must sign in first.");
        }

        String projectKey = "PRJ-" + UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase(Locale.ROOT);

        Project project = repository.create(
                projectKey,
                name.trim(),
                description == null ? "" : description.trim(),
                ProjectStatus.ACTIVE.name(),
                AppSession.getCurrentUser().getUserId()
        );

        undoStack.push(() -> repository.updateStatus(
                project.getProjectId(),
                ProjectStatus.ARCHIVED.name()
        ));

        rebuildCache();
        return project;
    }

    @Override
    public void changeStatus(long id, ProjectStatus newStatus) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Project ID must be positive.");
        }
        if (newStatus == null) {
            throw new IllegalArgumentException("Status is required.");
        }

        Project oldProject = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found."));
        ProjectStatus oldStatus = oldProject.getStatus();

        if (oldStatus == newStatus) {
            return;
        }

        repository.updateStatus(id, newStatus.name());
        undoStack.push(() -> repository.updateStatus(id, oldStatus.name()));
        rebuildCache();
    }

    @Override
    public List<Project> sortByDefects() throws SQLException {
        MaxHeap<Project> heap = new MaxHeap<>(
                (first, second) -> Integer.compare(
                        first.getOpenDefectCount(),
                        second.getOpenDefectCount()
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

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
