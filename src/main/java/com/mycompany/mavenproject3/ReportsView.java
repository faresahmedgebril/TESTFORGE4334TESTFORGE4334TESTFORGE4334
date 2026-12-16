/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReportsView {

    private final ReportService reportService;
    private final VBox root = new VBox(18);

    public ReportsView(ReportService reportService) {
        this.reportService = reportService;
    }

    public Node build() {
        root.setPadding(new Insets(26));
        root.setStyle("-fx-background-color: #F5F7FC;");

        Label title = new Label("Reports & Analytics");
        title.setStyle("-fx-font-size: 29px; -fx-font-weight: bold; -fx-text-fill: #10213F;");

        Label subtitle = new Label("Review project execution, test outcomes and open defects.");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #697991;");

        VBox heading = new VBox(5, title, subtitle);
        root.getChildren().add(heading);

        try {
            root.getChildren().add(buildOverview());
            root.getChildren().add(buildTabs());
        } catch (SQLException ex) {
            Label error = new Label("Unable to load reports: " + ex.getMessage());
            error.setWrapText(true);
            error.setStyle("-fx-text-fill: #B42318;");
            root.getChildren().add(error);
        }

        return root;
    }

    private Node buildOverview() throws SQLException {
        Map<String, Object> overview = reportService.getOverview();
        GridPane cards = new GridPane();
        cards.setHgap(12);
        cards.setVgap(12);

        cards.add(metricCard("Projects", value(overview, "projects"), "📁", "#EAF1FF", "#165DCC"), 0, 0);
        cards.add(metricCard("Test Cases", value(overview, "totalCases"), "🧪", "#E8F8F1", "#07865D"), 1, 0);
        cards.add(metricCard("Passed", value(overview, "passed"), "✓", "#E8F8F1", "#07865D"), 2, 0);
        cards.add(metricCard("Failed", value(overview, "failed"), "!", "#FFF0EF", "#C0392B"), 3, 0);
        cards.add(metricCard("Pass Rate", String.format("%.1f%%", ServiceAccess.doubleValue(overview.get("passRate"))), "%", "#F0EAFF", "#7845C5"), 4, 0);

        for (int i = 0; i < 5; i++) {
            javafx.scene.layout.ColumnConstraints constraints = new javafx.scene.layout.ColumnConstraints();
            constraints.setPercentWidth(20);
            constraints.setHgrow(Priority.ALWAYS);
            cards.getColumnConstraints().add(constraints);
        }
        return cards;
    }

    private Node metricCard(String label, String value, String icon, String background, String foreground) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(16));
        card.setMinHeight(112);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 14; -fx-border-color: #E2E9F3; -fx-border-radius: 14;");

        Label symbol = new Label(icon);
        symbol.setStyle("-fx-font-size: 19px; -fx-text-fill: " + foreground + "; -fx-background-color: " + background + "; -fx-background-radius: 9; -fx-padding: 7 10 7 10;");
        Label number = new Label(value);
        number.setStyle("-fx-font-size: 23px; -fx-font-weight: bold; -fx-text-fill: #10213F;");
        Label name = new Label(label);
        name.setStyle("-fx-font-size: 11px; -fx-text-fill: #71819A;");
        card.getChildren().addAll(symbol, number, name);
        return card;
    }

    private Node buildTabs() throws SQLException {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab execution = new Tab("Execution Summary");
        execution.setContent(buildExecutionTable(reportService.getProjectExecutionSummary()));

        Tab defects = new Tab("Open Defects");
        defects.setContent(buildDefectsTable(reportService.getOpenDefectsBySeverity()));

        Tab recent = new Tab("Recent Runs");
        recent.setContent(buildGenericTable(reportService.getRecentRuns()));

        tabs.getTabs().addAll(execution, defects, recent);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        return tabs;
    }

    private Node buildExecutionTable(List<Map<String, Object>> records) {
        List<ColumnSpec> columns = List.of(
                new ColumnSpec("Project", "projectName", "name", "project"),
                new ColumnSpec("Key", "projectKey", "key"),
                new ColumnSpec("Total Cases", "totalRunCases", "totalCases", "total_run_cases"),
                new ColumnSpec("Executed", "totalExecuted", "executed"),
                new ColumnSpec("Passed", "passed"),
                new ColumnSpec("Failed", "failed"),
                new ColumnSpec("Blocked", "blocked"),
                new ColumnSpec("Not Run", "notRun", "not_run"),
                new ColumnSpec("Pass Rate", "passRate", "pass_rate")
        );
        return buildTable(records, columns);
    }

    private Node buildDefectsTable(List<Map<String, Object>> records) {
        List<ColumnSpec> columns = List.of(
                new ColumnSpec("Project", "projectName", "name", "project"),
                new ColumnSpec("Severity", "severity"),
                new ColumnSpec("Open Defects", "openCount", "open_count", "count")
        );
        return buildTable(records, columns);
    }

    private Node buildGenericTable(List<Map<String, Object>> records) {
        List<ColumnSpec> columns = List.of(
                new ColumnSpec("Run", "runCode", "code", "name", "title"),
                new ColumnSpec("Project", "projectName", "projectKey", "project"),
                new ColumnSpec("Environment", "environment"),
                new ColumnSpec("Status", "status", "runStatus"),
                new ColumnSpec("Started", "startedAt", "createdAt", "date")
        );
        return buildTable(records, columns);
    }

    private Node buildTable(List<Map<String, Object>> records, List<ColumnSpec> specs) {
        TableView<Map<String, Object>> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No report data available."));
        table.setItems(FXCollections.observableArrayList(records == null ? List.of() : records));
        table.setStyle("-fx-background-color: white; -fx-border-color: #E2E9F3; -fx-border-radius: 12; -fx-background-radius: 12;");

        for (ColumnSpec spec : specs) {
            TableColumn<Map<String, Object>, String> column = new TableColumn<>(spec.title);
            column.setCellValueFactory(data -> new ReadOnlyStringWrapper(read(data.getValue(), spec.keys)));
            table.getColumns().add(column);
        }

        VBox box = new VBox(8);
        box.setPadding(new Insets(14, 0, 0, 0));
        Label count = new Label((records == null ? 0 : records.size()) + " records");
        count.setStyle("-fx-font-size: 11px; -fx-text-fill: #71819A;");
        box.getChildren().addAll(count, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        return box;
    }

    private String read(Map<String, Object> row, String... keys) {
        for (String key : keys) {
            for (Map.Entry<String, Object> entry : row.entrySet()) {
                if (ServiceAccess.normalize(entry.getKey()).equals(ServiceAccess.normalize(key))) {
                    Object value = entry.getValue();
                    if (value != null) {
                        if (key.toLowerCase().contains("rate") && value instanceof Number) return String.format("%.1f%%", ((Number) value).doubleValue());
                        return String.valueOf(value);
                    }
                }
            }
        }
        return "—";
    }

    private String value(Map<String, Object> map, String key) {
        Object result = map.get(key);
        return result == null ? "0" : String.valueOf(result);
    }

    private static final class ColumnSpec {
        private final String title;
        private final String[] keys;

        private ColumnSpec(String title, String... keys) {
            this.title = title;
            this.keys = keys;
        }
    }
}
