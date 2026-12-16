/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;



import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.SQLException;
import java.util.*;

public class ModuleTableView {

    private final Route route;
    private final ModuleService service;

    private TableView<Map<String, Object>> table =
            new TableView<>();

    private ObservableList<Map<String, Object>> master =
            FXCollections.observableArrayList();

    private FilteredList<Map<String, Object>> filtered;

    private TextField search;

    public ModuleTableView(
            Route route,
            ModuleService service
    ) {
        this.route = route;
        this.service = service;
    }

    public Node build() {

        VBox root = new VBox(18);

        root.setPadding(new Insets(25));

        root.setStyle("-fx-background-color: #F5F7FC;");

        root.getChildren().addAll(
                buildHeader(),
                buildToolbar(),
                buildTable()
        );

        VBox.setVgrow(table, Priority.ALWAYS);

        refresh();

        return root;
    }

    private Node buildHeader() {

        VBox box = new VBox(5);

        Label title = new Label(route.getTitle());

        title.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #10213F;"
        );

        Label description = new Label(
                getDescription()
        );

        description.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #6B7890;"
        );

        box.getChildren().addAll(
                title,
                description
        );

        return box;
    }

    private Node buildToolbar() {

        HBox toolbar = new HBox(12);

        toolbar.setAlignment(
                javafx.geometry.Pos.CENTER_LEFT
        );

        search = new TextField();

        search.setPromptText(
                "Search " + route.getTitle().toLowerCase() + "..."
        );

        search.setPrefWidth(330);

        filtered = new FilteredList<>(
                master,
                value -> true
        );

        search.textProperty().addListener(
                (obs, oldValue, newValue) -> {

                    String query = newValue == null
                            ? ""
                            : newValue.toLowerCase().trim();

                    filtered.setPredicate(row -> {

                        if (query.isEmpty()) return true;

                        return row.values().stream()
                                .filter(Objects::nonNull)
                                .anyMatch(value ->
                                        value.toString()
                                                .toLowerCase()
                                                .contains(query)
                                );
                    });
                }
        );

        Button add = new Button(
                "+ " + getAddText()
        );

        add.setStyle(
                "-fx-background-color: #0865E8;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 10 18 10 18;" +
                "-fx-font-weight: bold;"
        );

        add.setOnAction(e -> openCreateDialog());

        Button delete = new Button("Delete Selected");

        delete.setOnAction(e -> deleteSelected());

        toolbar.getChildren().addAll(
                search,
                add,
                delete
        );

        return toolbar;
    }

    private Node buildTable() {

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        table.setPlaceholder(
                new Label("No records available.")
        );

        table.setItems(filtered);

        return table;
    }

    private void refresh() {

        try {

            List<Map<String, Object>> rows =
                    service.getRows(route);

            master.setAll(rows);

            if (table.getColumns().isEmpty() && !rows.isEmpty()) {
                buildColumns(rows.get(0));
            }

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void buildColumns(Map<String, Object> sample) {

        for (String key : sample.keySet()) {

            // Internal primary key is used for CRUD only.
            if (key.equalsIgnoreCase("id")) {
                continue;
            }

            TableColumn<Map<String, Object>, String> column =
                    new TableColumn<>(key);

            column.setCellValueFactory(data -> {

                Object value = data.getValue().get(key);

                return new javafx.beans.property.SimpleStringProperty(
                        value == null ? "" : value.toString()
                );
            });

            table.getColumns().add(column);
        }
    }

    private void openCreateDialog() {

        Map<String, String> values = new LinkedHashMap<>();

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle("Create " + route.getTitle());

        dialog.setHeaderText(
                "Enter " + route.getTitle() + " information"
        );

        ButtonType save = new ButtonType(
                "Save",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                save,
                ButtonType.CANCEL
        );

        GridPane form = new GridPane();

        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(20));

        List<FieldDefinition> fields = getFields();

        int index = 0;

        for (FieldDefinition field : fields) {

            Control input;

            if (field.password()) {

                PasswordField password = new PasswordField();

                password.setPromptText(field.label());

                input = password;

            } else if (field.multiline()) {

                TextArea area = new TextArea();

                area.setPromptText(field.label());
                area.setPrefRowCount(3);

                input = area;

            } else {

                TextField text = new TextField();

                text.setPromptText(field.label());
                text.setText(field.defaultValue());

                input = text;
            }

            input.setMaxWidth(Double.MAX_VALUE);

            form.add(new Label(field.label()), 0, index);
            form.add(input, 1, index);

            Control finalInput = input;

            values.put(field.key(), null);

            if (input instanceof TextField text) {

                text.textProperty().addListener(
                        (obs, oldValue, newValue) ->
                                values.put(field.key(), newValue)
                );

            } else if (input instanceof PasswordField password) {

                password.textProperty().addListener(
                        (obs, oldValue, newValue) ->
                                values.put(field.key(), newValue)
                );

            } else if (input instanceof TextArea area) {

                area.textProperty().addListener(
                        (obs, oldValue, newValue) ->
                                values.put(field.key(), newValue)
                );
            }

            index++;
        }

        dialog.getDialogPane().setContent(form);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == save) {

            try {

                service.create(route, values);

                refresh();

                showInfo("Record created successfully.");

            } catch (Exception e) {

                showError(e.getMessage());
            }
        }
    }

    private List<FieldDefinition> getFields() {

        return switch (route) {

            case REQUIREMENTS -> List.of(
                    new FieldDefinition("project_id", "Project ID", "1"),
                    new FieldDefinition("requirement_key", "Requirement Key", "REQ-005"),
                    new FieldDefinition("title", "Title", ""),
                    new FieldDefinition("description", "Description", "", true, false),
                    new FieldDefinition("priority", "Priority", "MEDIUM"),
                    new FieldDefinition("requirement_status", "Status", "DRAFT")
            );

            case TEST_SUITES -> List.of(
                    new FieldDefinition("project_id", "Project ID", "1"),
                    new FieldDefinition("name", "Suite Name", ""),
                    new FieldDefinition("description", "Description", "", true, false)
            );

            case TEST_CASES -> List.of(
                    new FieldDefinition("project_id", "Project ID", "1"),
                    new FieldDefinition("suite_id", "Suite ID (Optional)", ""),
                    new FieldDefinition("case_key", "Test Case Key", "TC-005"),
                    new FieldDefinition("title", "Title", ""),
                    new FieldDefinition("preconditions", "Preconditions", "", true, false),
                    new FieldDefinition("expected_result", "Expected Result", "", true, false),
                    new FieldDefinition("priority", "Priority", "MEDIUM"),
                    new FieldDefinition("case_status", "Status", "DRAFT")
            );

            case TEST_RUNS -> List.of(
                    new FieldDefinition("project_id", "Project ID", "1"),
                    new FieldDefinition("run_code", "Run Code", "TR-024"),
                    new FieldDefinition("name", "Run Name", ""),
                    new FieldDefinition("environment", "Environment", "QA")
            );

            case DEFECTS -> List.of(
                    new FieldDefinition("project_id", "Project ID", "1"),
                    new FieldDefinition("defect_key", "Defect Key", "DF-105"),
                    new FieldDefinition("title", "Title", ""),
                    new FieldDefinition("description", "Description", "", true, false),
                    new FieldDefinition("steps_to_reproduce", "Steps to Reproduce", "", true, false),
                    new FieldDefinition("severity", "Severity", "MEDIUM"),
                    new FieldDefinition("priority", "Priority", "MEDIUM")
            );

            case TEAM -> List.of(
                    new FieldDefinition("full_name", "Full Name", ""),
                    new FieldDefinition("email", "Email", ""),
                    new FieldDefinition("password", "Initial Password", "", false, true),
                    new FieldDefinition("global_role", "Role", "TESTER")
            );

            default -> List.of();
        };
    }

    private String getDescription() {

        return switch (route) {

            case REQUIREMENTS ->
                    "Manage project requirements and track approval status.";

            case TEST_SUITES ->
                    "Organize test cases into reusable suites.";

            case TEST_CASES ->
                    "Create, organize and manage test cases.";

            case TEST_RUNS ->
                    "Execute test cases and track execution results.";

            case DEFECTS ->
                    "Track and manage reported software defects.";

            case TEAM ->
                    "Manage users, roles and team members.";

            default -> "Manage your application data.";
        };
    }

    private String getAddText() {

        return switch (route) {

            case REQUIREMENTS -> "Add Requirement";
            case TEST_SUITES -> "New Suite";
            case TEST_CASES -> "New Test Case";
            case TEST_RUNS -> "New Test Run";
            case DEFECTS -> "Report Defect";
            case TEAM -> "Add Member";

            default -> "Create";
        };
    }

    private void deleteSelected() {

        if (route == Route.TEAM) {
            showError("Team accounts cannot be deleted from this page.");
            return;
        }

        Map<String, Object> selected =
                table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Select a record first.");
            return;
        }

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        alert.setTitle("Confirm Delete");
        alert.setContentText(
                "Are you sure you want to delete this record?"
        );

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {

            try {

                long id = ((Number) selected.get("id")).longValue();

                service.delete(route, id);

                refresh();

            } catch (Exception e) {
                showError(e.getMessage());
            }
        }
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setHeaderText("Operation failed");
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showInfo(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setContentText(message);
        alert.showAndWait();
    }

    private record FieldDefinition(
            String key,
            String label,
            String defaultValue,
            boolean multiline,
            boolean password
    ) {

        FieldDefinition(String key, String label, String defaultValue) {
            this(key, label, defaultValue, false, false);
        }
    }
}