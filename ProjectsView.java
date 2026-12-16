/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class ProjectsView {

    private final ProjectController controller;

    private final VBox cardsContainer = new VBox(15);

    private TextField searchField;
    private ComboBox<String> filterBox;

    public ProjectsView(ProjectController controller) {
        this.controller = controller;
    }

    public Node build() {

        VBox root = new VBox(20);

        root.setPadding(new Insets(25));

        root.setStyle("-fx-background-color: #F5F7FC;");

        root.getChildren().add(buildHeader());

        root.getChildren().add(buildToolbar());

        root.getChildren().add(cardsContainer);

        ScrollPane scroll = new ScrollPane(root);

        scroll.setFitToWidth(true);

        scroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        VBox.setVgrow(cardsContainer, Priority.ALWAYS);

        refresh();

        return scroll;
    }

    private Node buildHeader() {

        HBox header = new HBox(15);

        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(5);

        Label title = new Label("Projects");

        title.setStyle(
                "-fx-font-size: 29px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #10213F;"
        );

        Label subtitle = new Label(
                "Manage your testing projects and teams"
        );

        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #697991;"
        );

        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button add = primaryButton("+ New Project");

        add.setOnAction(e -> createProjectDialog());

        header.getChildren().addAll(
                titleBox,
                spacer,
                add
        );

        return header;
    }

    private Node buildToolbar() {

        HBox toolbar = new HBox(12);

        toolbar.setAlignment(Pos.CENTER_LEFT);

        searchField = new TextField();

        searchField.setPromptText("Search projects...");
        searchField.setPrefWidth(320);

        searchField.textProperty().addListener(
                (obs, oldValue, newValue) -> refresh()
        );

        filterBox = new ComboBox<>();

        filterBox.getItems().addAll(
                "All",
                "Active",
                "In Progress",
                "On Hold",
                "Completed",
                "Archived"
        );

        filterBox.setValue("All");

        filterBox.setOnAction(e -> refresh());

        Button undo = new Button("↶ Undo");

        undo.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent e) {
                try {
                    
                    if (controller.undo()) {
                        refresh();
                        showInfo("Last operation was undone.");
                    } else {
                        showInfo("Nothing to undo.");
                    }
                    
                } catch (SQLException ex) {
                    showError(ex.getMessage());
                }
            }
        });

        Button sort = new Button("Sort by Open Defects");

        sort.setOnAction(e -> sortByDefects());

        toolbar.getChildren().addAll(
                searchField,
                filterBox,
                undo,
                sort
        );

        return toolbar;
    }

    private void refresh() {

        try {

            List<Project> projects =
                    controller.getProjects(
                            searchField == null
                                    ? ""
                                    : searchField.getText()
                    );

            String filter = filterBox == null
                    ? "All"
                    : filterBox.getValue();

            if (filter != null && !filter.equals("All")) {

                projects.removeIf(
                        p -> !p.getStatus().displayName().equals(filter)
                );
            }

            renderCards(projects);

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void renderCards(List<Project> projects) {

        cardsContainer.getChildren().clear();

        if (projects.isEmpty()) {

            Label empty = new Label("No projects found.");

            empty.setStyle(
                    "-fx-font-size: 17px;" +
                    "-fx-text-fill: #8290A5;"
            );

            cardsContainer.getChildren().add(empty);

            return;
        }

        GridPane grid = new GridPane();

        grid.setHgap(16);
        grid.setVgap(16);

        for (int i = 0; i < 4; i++) {

            ColumnConstraints column = new ColumnConstraints();

            column.setPercentWidth(25);
            column.setHgrow(Priority.ALWAYS);

            grid.getColumnConstraints().add(column);
        }

        for (int i = 0; i < projects.size(); i++) {

            Project project = projects.get(i);

            grid.add(
                    createProjectCard(project),
                    i % 4,
                    i / 4
            );
        }

        cardsContainer.getChildren().add(grid);
    }

    private VBox createProjectCard(Project project) {

        VBox card = new VBox(12);

        card.setPadding(new Insets(18));

        card.setPrefHeight(220);

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: #E2E9F3;" +
                "-fx-border-radius: 16;"
        );

        Label icon = new Label(
                getProjectIcon(project.getName())
        );

        icon.setStyle(
                "-fx-font-size: 35px;" +
                "-fx-text-fill: #0965E9;"
        );

        Label name = new Label(project.getName());

        name.setWrapText(true);

        name.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #10213F;"
        );

        Label key = new Label(project.getProjectKey());

        key.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #8996AB;"
        );

        Label type = new Label(project.getDescription());

        type.setWrapText(true);

        type.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #62728C;"
        );

        HBox numbers = new HBox(9);

        Label cases = new Label(
                project.getTestCaseCount() + " Test Cases"
        );

        Label defects = new Label(
                project.getOpenDefectCount() + " Defects"
        );

        cases.setStyle("-fx-font-size: 11px;");
        defects.setStyle("-fx-font-size: 11px;");

        numbers.getChildren().addAll(
                cases,
                new Label("|"),
                defects
        );

        Label status = new Label(
                project.getStatus().displayName()
        );

        status.setPadding(new Insets(5, 10, 5, 10));

        status.setStyle(statusStyle(project.getStatus()));

        Button details = new Button("View Details →");

        details.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #0865E8;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;"
        );

        ContextMenu actions = new ContextMenu();

        MenuItem active = new MenuItem("Set Active");
        MenuItem inProgress = new MenuItem("Set In Progress");
        MenuItem onHold = new MenuItem("Set On Hold");
        MenuItem completed = new MenuItem("Set Completed");
        MenuItem archive = new MenuItem("Archive Project");

        active.setOnAction(e ->
                changeStatus(project, ProjectStatus.ACTIVE)
        );

        inProgress.setOnAction(e ->
                changeStatus(project, ProjectStatus.IN_PROGRESS)
        );

        onHold.setOnAction(e ->
                changeStatus(project, ProjectStatus.ON_HOLD)
        );

        completed.setOnAction(e ->
                changeStatus(project, ProjectStatus.COMPLETED)
        );

        archive.setOnAction(e ->
                changeStatus(project, ProjectStatus.ARCHIVED)
        );

        actions.getItems().addAll(
                active,
                inProgress,
                onHold,
                completed,
                new SeparatorMenuItem(),
                archive
        );

        Button more = new Button("⋮");

        more.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-font-size: 20px;"
        );

        more.setOnAction(e ->
                actions.show(more, javafx.geometry.Side.BOTTOM, 0, 0)
        );

        HBox statusRow = new HBox(
                8,
                status,
                new Region(),
                more
        );

        HBox.setHgrow(
                statusRow.getChildren().get(1),
                Priority.ALWAYS
        );

        card.getChildren().addAll(
                icon,
                name,
                key,
                type,
                numbers,
                statusRow,
                details
        );

        return card;
    }

    private void createProjectDialog() {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Create Project");
        dialog.setHeaderText("Project Information");

        ButtonType save = new ButtonType(
                "Create",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                save,
                ButtonType.CANCEL
        );

        TextField name = new TextField();
        name.setPromptText("Project Name");

        TextArea description = new TextArea();

        description.setPromptText("Project Description");
        description.setPrefRowCount(4);

        GridPane form = new GridPane();

        form.setHgap(12);
        form.setVgap(15);

        form.setPadding(new Insets(18));

        form.addRow(0, new Label("Name"), name);
        form.addRow(1, new Label("Description"), description);

        dialog.getDialogPane().setContent(form);

        Button create = (Button) dialog.getDialogPane()
                .lookupButton(save);

        create.addEventFilter(
                javafx.event.ActionEvent.ACTION,
                event -> {

                    if (name.getText().isBlank()) {

                        showError("Project name is required.");

                        event.consume();
                    }
                }
        );

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == save) {

            try {

                controller.createProject(
                        name.getText(),
                        description.getText()
                );

                refresh();

                showInfo("Project created successfully.");

            } catch (Exception e) {
                showError(e.getMessage());
            }
        }
    }

    private void changeStatus(
            Project project,
            ProjectStatus status
    ) {

        try {

            controller.changeProjectStatus(
                    project.getProjectId(),
                    status
            );

            refresh();

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void sortByDefects() {

        try {

            renderCards(controller.getProjectsByDefects());

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private String getProjectIcon(String name) {

        String text = name.toLowerCase();

        if (text.contains("bank")) return "🏦";
        if (text.contains("game")) return "🎮";
        if (text.contains("mobile")) return "📱";
        if (text.contains("security")) return "🛡";

        return "🛒";
    }

    private String statusStyle(ProjectStatus status) {

        String background;
        String foreground;

        switch (status) {

            case ACTIVE:
                background = "#DCF8EB";
                foreground = "#07865D";
                break;

            case IN_PROGRESS:
                background = "#FFF1D7";
                foreground = "#B87919";
                break;

            case COMPLETED:
                background = "#DCEAFF";
                foreground = "#1265E9";
                break;

            case ARCHIVED:
                background = "#EAEFF6";
                foreground = "#65738A";
                break;

            default:
                background = "#F1E5FF";
                foreground = "#8439C5";
        }

        return
                "-fx-background-color: " + background + ";" +
                "-fx-text-fill: " + foreground + ";" +
                "-fx-background-radius: 15;" +
                "-fx-font-size: 11px;";
    }

    private Button primaryButton(String text) {

        Button button = new Button(text);

        button.setStyle(
                "-fx-background-color: #0865E8;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 11 20 11 20;" +
                "-fx-cursor: hand;"
        );

        return button;
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("TESTFORGE");
        alert.setHeaderText("Operation Failed");
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showInfo(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("TESTFORGE");
        alert.setContentText(message);

        alert.showAndWait();
    }
}