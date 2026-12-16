package com.mycompany.mavenproject3;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class UnifiedDashboardView {

    private final ProjectController projectController;
    private final Navigator navigator;

    private final VBox page = new VBox(20);
    private final TilePane statisticsPane = new TilePane();
    private final FlowPane projectsPane = new FlowPane();
    private final List<VBox> projectCards = new ArrayList<>();

    private TextField searchField;
    private ComboBox<String> statusFilter;
    private ComboBox<String> sortBox;
    private Label resultCount;

    public UnifiedDashboardView(ProjectController projectController, Navigator navigator) {
        this.projectController = projectController;
        this.navigator = navigator;
    }

    public Node build() {
        page.setPadding(new Insets(25));
        page.setFillWidth(true);
        page.setStyle("-fx-background-color: #F5F7FC;");

        page.getChildren().addAll(
                buildHeader(),
                buildHero(),
                buildStatistics(),
                buildToolbar(),
                buildProjectsSection()
        );

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setStyle("-fx-background: #F5F7FC; -fx-background-color: #F5F7FC;");
        scroll.viewportBoundsProperty().addListener((obs, oldBounds, bounds) ->
                updateProjectCardWidths(bounds.getWidth())
        );

        refreshDashboard();
        return scroll;
    }

    private Node buildHeader() {
        VBox box = new VBox(5);

        Label title = new Label("Workspace Overview");
        title.setStyle("-fx-font-size: 29px; -fx-font-weight: bold; -fx-text-fill: #10213F;");

        Label subtitle = new Label("Monitor projects, test coverage and defect activity in one place.");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #697991;");
        subtitle.setWrapText(true);

        box.getChildren().addAll(title, subtitle);
        return box;
    }

    private Node buildHero() {
        HBox hero = new HBox(18);
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.setPadding(new Insets(24));
        hero.setMinHeight(145);
        hero.setStyle(
                "-fx-background-color: linear-gradient(to right, #DCEBFF, #EEF5FF);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: #D4E3F8;" +
                "-fx-border-radius: 18;"
        );

        VBox copy = new VBox(8);
        HBox.setHgrow(copy, Priority.ALWAYS);

        Label eyebrow = new Label("TEST MANAGEMENT WORKSPACE");
        eyebrow.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #1265D8;");

        Label title = new Label("Build Better. Test Smarter.");
        title.setWrapText(true);
        title.setStyle("-fx-font-size: 27px; -fx-font-weight: bold; -fx-text-fill: #081B3B;");

        Label description = new Label("Your projects and testing activity, connected to your workspace data.");
        description.setWrapText(true);
        description.setStyle("-fx-font-size: 13px; -fx-text-fill: #344B72;");

        copy.getChildren().addAll(eyebrow, title, description);

        StackPane emblem = new StackPane();
        emblem.setMinSize(105, 105);
        emblem.setPrefSize(105, 105);
        emblem.setMaxSize(105, 105);
        emblem.setStyle("-fx-background-color: rgba(255,255,255,0.65); -fx-background-radius: 22;");

        Label shield = new Label("🛡");
        shield.setStyle("-fx-font-size: 48px;");
        emblem.getChildren().add(shield);

        hero.getChildren().addAll(copy, emblem);
        return hero;
    }

    private Node buildStatistics() {
        statisticsPane.setHgap(14);
        statisticsPane.setVgap(14);
        statisticsPane.setPrefTileWidth(205);
        statisticsPane.setPrefTileHeight(108);
        statisticsPane.setTileAlignment(Pos.TOP_LEFT);
        statisticsPane.setAlignment(Pos.TOP_LEFT);
        statisticsPane.setMaxWidth(Double.MAX_VALUE);
        return statisticsPane;
    }

    private VBox statisticCard(String icon, String value, String caption, String accent, String tint) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(15));
        card.setMinWidth(180);
        card.setPrefWidth(220);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-border-color: #E2E9F3; -fx-border-radius: 15;");

        HBox row = new HBox(11);
        row.setAlignment(Pos.CENTER_LEFT);

        StackPane iconBox = new StackPane();
        iconBox.setMinSize(43, 43);
        iconBox.setPrefSize(43, 43);
        iconBox.setStyle("-fx-background-color: " + tint + "; -fx-background-radius: 12;");

        Label symbol = new Label(icon);
        symbol.setStyle("-fx-font-size: 20px; -fx-text-fill: " + accent + ";");
        iconBox.getChildren().add(symbol);

        VBox details = new VBox(2);
        Label number = new Label(value);
        number.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #10213F;");

        Label name = new Label(caption);
        name.setWrapText(true);
        name.setStyle("-fx-font-size: 11px; -fx-text-fill: #71819A;");

        details.getChildren().addAll(number, name);
        row.getChildren().addAll(iconBox, details);
        card.getChildren().add(row);
        return card;
    }

    private Node buildToolbar() {
        FlowPane toolbar = new FlowPane(10, 10);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        searchField = new TextField();
        searchField.setPromptText("Search projects...");
        searchField.setPrefWidth(270);
        searchField.setPrefHeight(39);
        searchField.textProperty().addListener((obs, oldValue, newValue) -> refreshDashboard());

        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All Statuses", "Active", "In Progress", "On Hold", "Completed", "Archived");
        statusFilter.setValue("All Statuses");
        statusFilter.setPrefWidth(150);
        statusFilter.setOnAction(e -> refreshDashboard());

        sortBox = new ComboBox<>();
        sortBox.getItems().addAll("Default", "Name A-Z", "Most Open Defects", "Most Test Cases");
        sortBox.setValue("Default");
        sortBox.setPrefWidth(175);
        sortBox.setOnAction(e -> refreshDashboard());

        Button refresh = new Button("↻ Refresh");
        refresh.setStyle(controlButtonStyle());
        refresh.setOnAction(e -> refreshDashboard());

        Button manage = new Button("Manage Projects →");
        manage.setStyle(primaryButtonStyle());
        manage.setOnAction(e -> navigator.navigateTo(Route.PROJECTS));

        toolbar.getChildren().addAll(searchField, statusFilter, sortBox, refresh, manage);
        return toolbar;
    }

    private Node buildProjectsSection() {
        VBox section = new VBox(12);

        HBox heading = new HBox(10);
        heading.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Projects");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #10213F;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        resultCount = new Label("0 projects");
        resultCount.setStyle("-fx-font-size: 11px; -fx-text-fill: #71819A;");

        heading.getChildren().addAll(title, spacer, resultCount);

        projectsPane.setHgap(16);
        projectsPane.setVgap(16);
        projectsPane.setAlignment(Pos.TOP_LEFT);
        projectsPane.setMaxWidth(Double.MAX_VALUE);

        section.getChildren().addAll(heading, projectsPane);
        return section;
    }

    private void refreshDashboard() {
        if (searchField == null || statusFilter == null || sortBox == null) {
            return;
        }

        try {
            List<Project> allProjects = projectController.getProjects("");
            updateStatistics(allProjects);

            String query = searchField.getText() == null ? "" : searchField.getText().trim();
            List<Project> filtered = new ArrayList<>(projectController.getProjects(query));

            String selectedStatus = statusFilter.getValue();
            if (selectedStatus != null && !selectedStatus.equals("All Statuses")) {
                filtered.removeIf(project -> project.getStatus() == null
                        || !project.getStatus().displayName().equalsIgnoreCase(selectedStatus));
            }

            sortProjects(filtered, sortBox.getValue());
            renderProjects(filtered);
        } catch (SQLException ex) {
            showError("Unable to load dashboard data: " + ex.getMessage());
        }
    }

    private void updateStatistics(List<Project> projects) {
        long total = projects.size();
        long active = projects.stream().filter(p -> p.getStatus() == ProjectStatus.ACTIVE).count();
        long inProgress = projects.stream().filter(p -> p.getStatus() == ProjectStatus.IN_PROGRESS).count();
        long completed = projects.stream().filter(p -> p.getStatus() == ProjectStatus.COMPLETED).count();
        long testCases = projects.stream().mapToLong(Project::getTestCaseCount).sum();
        long openDefects = projects.stream().mapToLong(Project::getOpenDefectCount).sum();

        statisticsPane.getChildren().setAll(
                statisticCard("📁", String.valueOf(total), "Total Projects", "#1265E9", "#EAF1FF"),
                statisticCard("✓", String.valueOf(active), "Active Projects", "#07865D", "#E8F8F1"),
                statisticCard("🧪", String.valueOf(testCases), "Test Cases", "#7845C5", "#F0EAFF"),
                statisticCard("🐞", String.valueOf(openDefects), "Open Defects", "#C0392B", "#FFF0EF")
        );
    }

    private void sortProjects(List<Project> projects, String sortMode) {
        if (sortMode == null) {
            return;
        }

        switch (sortMode) {
            case "Name A-Z" -> projects.sort(Comparator.comparing(
                    project -> safe(project.getName()), String.CASE_INSENSITIVE_ORDER));
            case "Most Open Defects" -> projects.sort(Comparator.comparingInt(Project::getOpenDefectCount).reversed());
            case "Most Test Cases" -> projects.sort(Comparator.comparingInt(Project::getTestCaseCount).reversed());
            default -> {
            }
        }
    }

    private void renderProjects(List<Project> projects) {
        projectsPane.getChildren().clear();
        projectCards.clear();

        if (resultCount != null) {
            resultCount.setText(projects.size() + (projects.size() == 1 ? " project" : " projects"));
        }

        if (projects.isEmpty()) {
            VBox empty = new VBox(8);
            empty.setPadding(new Insets(28));
            empty.setAlignment(Pos.CENTER_LEFT);
            empty.setStyle("-fx-background-color: white; -fx-background-radius: 14; -fx-border-color: #E2E9F3; -fx-border-radius: 14;");

            Label message = new Label("No projects found.");
            message.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #53617D;");
            Label hint = new Label("Try another search or open Manage Projects to create a project.");
            hint.setWrapText(true);
            hint.setStyle("-fx-font-size: 12px; -fx-text-fill: #71819A;");

            Button manage = new Button("Manage Projects");
            manage.setStyle(primaryButtonStyle());
            manage.setOnAction(e -> navigator.navigateTo(Route.PROJECTS));
            empty.getChildren().addAll(message, hint, manage);
            projectsPane.getChildren().add(empty);
            return;
        }

        for (Project project : projects) {
            VBox card = createProjectCard(project);
            projectCards.add(card);
            projectsPane.getChildren().add(card);
        }

        updateProjectCardWidths(projectsPane.getWidth());
    }

    private VBox createProjectCard(Project project) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(18));
        card.setMinWidth(250);
        card.setPrefWidth(340);
        card.setMaxWidth(460);
        card.setMinHeight(205);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-border-color: #E2E9F3; -fx-border-radius: 16;");

        HBox top = new HBox(10);
        top.setAlignment(Pos.TOP_LEFT);

        StackPane iconBox = new StackPane();
        iconBox.setMinSize(48, 48);
        iconBox.setPrefSize(48, 48);
        iconBox.setStyle("-fx-background-color: #EAF1FF; -fx-background-radius: 12;");
        Label icon = new Label(projectIcon(project.getName()));
        icon.setStyle("-fx-font-size: 24px;");
        iconBox.getChildren().add(icon);

        VBox nameBox = new VBox(4);
        HBox.setHgrow(nameBox, Priority.ALWAYS);

        Label name = new Label(safe(project.getName()));
        name.setWrapText(true);
        name.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #10213F;");

        Label key = new Label(safe(project.getProjectKey()));
        key.setStyle("-fx-font-size: 10px; -fx-text-fill: #8996AB;");
        nameBox.getChildren().addAll(name, key);

        Label status = new Label(project.getStatus() == null ? "Unknown" : project.getStatus().displayName());
        status.setPadding(new Insets(5, 9, 5, 9));
        status.setStyle(statusStyle(project.getStatus()));

        top.getChildren().addAll(iconBox, nameBox, status);

        Label description = new Label(safe(project.getDescription()));
        description.setWrapText(true);
        description.setMaxHeight(52);
        description.setStyle("-fx-font-size: 12px; -fx-text-fill: #62728C;");

        Separator separator = new Separator();

        HBox metrics = new HBox(10);
        metrics.setAlignment(Pos.CENTER_LEFT);
        Label cases = new Label("🧪 " + project.getTestCaseCount() + " Test Cases");
        Label defects = new Label("🐞 " + project.getOpenDefectCount() + " Open Defects");
        cases.setStyle("-fx-font-size: 11px; -fx-text-fill: #53617D;");
        defects.setStyle("-fx-font-size: 11px; -fx-text-fill: #53617D;");
        metrics.getChildren().addAll(cases, defects);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button open = new Button("Manage Project →");
        open.setStyle("-fx-background-color: transparent; -fx-text-fill: #0865E8; -fx-font-weight: bold; -fx-cursor: hand;");
        open.setOnAction(e -> navigator.navigateTo(Route.PROJECTS));

        card.getChildren().addAll(top, description, separator, metrics, spacer, open);
        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-border-color: #A8C9F8; -fx-border-radius: 16;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-border-color: #E2E9F3; -fx-border-radius: 16;"));
        return card;
    }

    private void updateProjectCardWidths(double availableWidth) {
        if (availableWidth <= 0 || projectCards.isEmpty()) {
            return;
        }

        double usableWidth = Math.max(250, availableWidth - 55);
        int columns = usableWidth >= 1350 ? 3 : usableWidth >= 850 ? 2 : 1;
        double gaps = 16.0 * (columns - 1);
        double cardWidth = (usableWidth - gaps) / columns;
        cardWidth = Math.max(250, Math.min(460, cardWidth));

        for (VBox card : projectCards) {
            card.setPrefWidth(cardWidth);
        }
    }

    private String projectIcon(String name) {
        String value = safe(name).toLowerCase();
        if (value.contains("security")) return "🛡";
        if (value.contains("mobile")) return "📱";
        if (value.contains("api")) return "⚙";
        if (value.contains("database")) return "🗄";
        if (value.contains("web")) return "🌐";
        return "📁";
    }

    private String statusStyle(ProjectStatus status) {
        if (status == ProjectStatus.ACTIVE) {
            return "-fx-background-color: #DCF8EB; -fx-text-fill: #07865D; -fx-background-radius: 15; -fx-font-size: 10px;";
        }
        if (status == ProjectStatus.IN_PROGRESS) {
            return "-fx-background-color: #FFF1D7; -fx-text-fill: #B87919; -fx-background-radius: 15; -fx-font-size: 10px;";
        }
        if (status == ProjectStatus.COMPLETED) {
            return "-fx-background-color: #DCEAFF; -fx-text-fill: #1265E9; -fx-background-radius: 15; -fx-font-size: 10px;";
        }
        if (status == ProjectStatus.ARCHIVED) {
            return "-fx-background-color: #EAEFF6; -fx-text-fill: #65738A; -fx-background-radius: 15; -fx-font-size: 10px;";
        }
        return "-fx-background-color: #F1E5FF; -fx-text-fill: #8439C5; -fx-background-radius: 15; -fx-font-size: 10px;";
    }

    private String controlButtonStyle() {
        return "-fx-background-color: white; -fx-text-fill: #17345D; -fx-border-color: #DCE4F0; -fx-background-radius: 9; -fx-border-radius: 9; -fx-padding: 9 14 9 14; -fx-cursor: hand;";
    }

    private String primaryButtonStyle() {
        return "-fx-background-color: #0865E8; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 10 18 10 18; -fx-cursor: hand;";
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("TESTFORGE");
        alert.setHeaderText("Dashboard Error");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
