package com.mycompany.mavenproject3;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TestRunsView {

    private final ModuleService moduleService;
    private final TestRunService testRunService;
    private final ObservableList<RunRow> rows = FXCollections.observableArrayList();
    private final TableView<RunRow> table = new TableView<>();
    private TextField searchField;
    private ComboBox<String> statusFilter;
    private Label totalLabel;

    public TestRunsView(ModuleService moduleService, TestRunService testRunService) {
        this.moduleService = moduleService;
        this.testRunService = testRunService;
    }

    public Node build() {
        VBox root = new VBox(18);
        root.setPadding(new Insets(26));
        root.setStyle("-fx-background-color: #F5F7FC;");

        Label title = new Label("Test Runs");
        title.setStyle("-fx-font-size: 29px; -fx-font-weight: bold; -fx-text-fill: #10213F;");

        Label subtitle = new Label("Track test execution cycles, environments and results.");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #697991;");

        VBox heading = new VBox(5, title, subtitle);

        searchField = new TextField();
        searchField.setPromptText("Search runs, projects or environments...");
        searchField.setPrefWidth(330);
        searchField.textProperty().addListener((obs, oldValue, newValue) -> applyFilters());

        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All Statuses", "PLANNED", "IN_PROGRESS", "COMPLETED", "CANCELLED");
        statusFilter.setValue("All Statuses");
        statusFilter.setOnAction(event -> applyFilters());

        Button refresh = new Button("↻ Refresh");
        refresh.setOnAction(event -> refresh());
        refresh.setStyle("-fx-background-color: white; -fx-text-fill: #17345D; -fx-border-color: #DCE4F0; -fx-background-radius: 9; -fx-border-radius: 9; -fx-padding: 9 16 9 16;");

        HBox toolbar = new HBox(10, searchField, statusFilter, refresh);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        totalLabel = new Label("0 test runs");
        totalLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #71819A;");

        configureTable();
        VBox.setVgrow(table, Priority.ALWAYS);
        root.getChildren().addAll(heading, toolbar, totalLabel, table);
        refresh();
        return root;
    }

    private void configureTable() {
        table.setItems(rows);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No test runs found."));
        table.setStyle("-fx-background-color: white; -fx-border-color: #E2E9F3; -fx-border-radius: 12; -fx-background-radius: 12;");

        table.getColumns().setAll(
                column("Run ID", RunRow::getCode, 115),
                column("Run Name", RunRow::getName, 190),
                column("Project", RunRow::getProject, 155),
                column("Environment", RunRow::getEnvironment, 140),
                column("Build", RunRow::getBuild, 100),
                column("Status", RunRow::getStatus, 125),
                column("Started", RunRow::getStarted, 150)
        );
    }

    private TableColumn<RunRow, String> column(
            String title,
            java.util.function.Function<RunRow, String> mapper,
            double width
    ) {
        TableColumn<RunRow, String> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(data -> new ReadOnlyStringWrapper(mapper.apply(data.getValue())));
        return column;
    }

    private void refresh() {
        try {
            List<Map<String, Object>> records = moduleService.getRows(Route.TEST_RUNS);
            List<RunRow> loaded = new ArrayList<>(records.size());
            for (Map<String, Object> record : records) {
                loaded.add(RunRow.from(record));
            }
            rows.setAll(loaded);
            applyFilters();
        } catch (SQLException exception) {
            showMessage("Unable to load test runs: " + exception.getMessage());
        }
    }

    private void applyFilters() {
        if (searchField == null || statusFilter == null) {
            return;
        }

        String query = searchField.getText() == null
                ? ""
                : searchField.getText().trim().toLowerCase(Locale.ROOT);
        String selectedStatus = statusFilter.getValue();

        ObservableList<RunRow> filtered = FXCollections.observableArrayList();
        for (RunRow row : rows) {
            boolean matchesText = query.isEmpty() || row.searchText().contains(query);
            boolean matchesStatus = selectedStatus == null
                    || selectedStatus.equals("All Statuses")
                    || row.getStatus().equalsIgnoreCase(selectedStatus);
            if (matchesText && matchesStatus) {
                filtered.add(row);
            }
        }

        table.setItems(filtered);
        if (totalLabel != null) {
            totalLabel.setText(filtered.size() + " test runs");
        }
    }

    private void showMessage(String message) {
        Label feedback = new Label(message);
        feedback.setWrapText(true);
        feedback.setStyle("-fx-text-fill: #B42318; -fx-font-size: 12px;");
        if (table.getParent() instanceof VBox parent && !parent.getChildren().contains(feedback)) {
            parent.getChildren().add(Math.max(0, parent.getChildren().size() - 1), feedback);
        }
    }

    private static final class RunRow {
        private final String code;
        private final String name;
        private final String project;
        private final String environment;
        private final String build;
        private final String status;
        private final String started;

        private RunRow(
                String code,
                String name,
                String project,
                String environment,
                String build,
                String status,
                String started
        ) {
            this.code = code;
            this.name = name;
            this.project = project;
            this.environment = environment;
            this.build = build;
            this.status = status;
            this.started = started;
        }

        private static RunRow from(Map<String, Object> source) {
            return new RunRow(
                    value(source, "Run ID", "runCode", "code", "testRunId", "id"),
                    value(source, "Run Name", "name", "runName", "title"),
                    value(source, "Project", "projectName", "project", "projectKey"),
                    value(source, "Environment", "environment", "testEnvironment"),
                    value(source, "Build", "buildVersion", "build", "version"),
                    value(source, "Status", "runStatus", "status"),
                    value(source, "Started", "startedAt", "plannedAt", "createdAt")
            );
        }

        private static String value(Map<String, Object> source, String... names) {
            for (String name : names) {
                for (Map.Entry<String, Object> entry : source.entrySet()) {
                    if (normalize(entry.getKey()).equals(normalize(name))) {
                        return entry.getValue() == null ? "" : String.valueOf(entry.getValue());
                    }
                }
            }
            return "";
        }

        private static String normalize(String value) {
            return value == null
                    ? ""
                    : value.replaceAll("[^A-Za-z0-9]", "").toLowerCase(Locale.ROOT);
        }

        private String searchText() {
            return (code + " " + name + " " + project + " " + environment + " " + build + " " + status)
                    .toLowerCase(Locale.ROOT);
        }

        public String getCode() { return code; }
        public String getName() { return name; }
        public String getProject() { return project; }
        public String getEnvironment() { return environment; }
        public String getBuild() { return build; }
        public String getStatus() { return status; }
        public String getStarted() { return started; }
    }
}
