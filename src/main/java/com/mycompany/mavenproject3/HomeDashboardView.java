/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;



import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HomeDashboardView {

    private final DashboardService service;
    private final Navigator navigator;

    private VBox root;

    public HomeDashboardView(
            DashboardService service,
            Navigator navigator
    ) {
        this.service = service;
        this.navigator = navigator;
    }

    public Node build() {

        root = new VBox(18);

        root.setPadding(new Insets(23, 27, 30, 27));

        root.setStyle(
                "-fx-background-color: #F5F7FC;"
        );

        ScrollPane scroll = new ScrollPane(root);

        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        try {

            loadDashboard();

        } catch (SQLException e) {

            showDatabaseError(e);
        }

        return scroll;
    }

    private void loadDashboard() throws SQLException {

        DashboardSummary summary = service.getSummary();

        root.getChildren().clear();

        root.getChildren().add(buildWelcomeBanner());

        root.getChildren().add(
                buildStatistics(summary)
        );

        HBox middle = new HBox(18);

        VBox.setVgrow(middle, Priority.ALWAYS);

        VBox.setVgrow(
                buildExecutionOverview(summary),
                Priority.ALWAYS
        );

        VBox execution = buildExecutionOverview(summary);
        VBox activity = buildRecentActivity(summary);

        HBox.setHgrow(execution, Priority.SOMETIMES);
        HBox.setHgrow(activity, Priority.ALWAYS);

        middle.getChildren().addAll(execution, activity);

        root.getChildren().add(middle);
    }

    // ------------------------------------------
    // WELCOME BANNER
    // ------------------------------------------

    private HBox buildWelcomeBanner() {

        HBox banner = new HBox(22);

        banner.setAlignment(Pos.CENTER_LEFT);

        banner.setPadding(new Insets(25));

        banner.setMinHeight(125);

        banner.setStyle(
                "-fx-background-color: linear-gradient(to right, #DDEBFF, #EFF6FF);" +
                "-fx-background-radius: 17;" +
                "-fx-border-color: #D5E4FA;" +
                "-fx-border-radius: 17;"
        );

        VBox text = new VBox(9);

        User user = AppSession.getCurrentUser();

        String userName = user == null
                ? "User"
                : user.getFullName();

        Label title = new Label("TESTFORGE");

        title.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #10213F;"
        );

        Label welcome = new Label(
                "Welcome back, " + userName
        );

        welcome.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #24528E;"
        );

        Label subtitle = new Label(
                "Professional Test Management for Better Quality"
        );

        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #526B91;"
        );

        text.getChildren().addAll(
                title,
                welcome,
                subtitle
        );

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label shield = new Label("🛡");

        shield.setStyle(
                "-fx-font-size: 70px;"
        );

        Label code = new Label("</>");

        code.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #0965E9;"
        );

        VBox visual = new VBox(5, shield, code);

        visual.setAlignment(Pos.CENTER);

        banner.getChildren().addAll(
                text,
                spacer,
                visual
        );

        return banner;
    }

    // ------------------------------------------
    // STATISTICS
    // ------------------------------------------

    private HBox buildStatistics(
            DashboardSummary summary
    ) {

        HBox cards = new HBox(14);

        cards.getChildren().addAll(

                statisticCard(
                        "▤",
                        summary.totalCases(),
                        "Total Test Cases",
                        "#E8F1FF",
                        "#1265E9"
                ),

                statisticCard(
                        "✓",
                        summary.passed(),
                        "Passed",
                        "#E6F8F0",
                        "#10A879"
                ),

                statisticCard(
                        "!",
                        summary.failed(),
                        "Failed",
                        "#FFF0EA",
                        "#E87932"
                ),

                statisticCard(
                        "Ⅱ",
                        summary.blocked(),
                        "Blocked",
                        "#F3EAFF",
                        "#944CE3"
                )
        );

        return cards;
    }

    private VBox statisticCard(
            String icon,
            long value,
            String caption,
            String background,
            String accent
    ) {

        Label symbol = new Label(icon);

        symbol.setStyle(
                "-fx-font-size: 25px;" +
                "-fx-text-fill: " + accent + ";"
        );

        Label number = new Label(
                String.valueOf(value)
        );

        number.setStyle(
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #10213F;"
        );

        Label title = new Label(caption);

        title.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #5A6B87;"
        );

        VBox card = new VBox(
                7,
                symbol,
                number,
                title
        );

        card.setPadding(new Insets(17));

        card.setMinHeight(115);

        card.setStyle(
                "-fx-background-color: " + background + ";" +
                "-fx-background-radius: 15;" +
                "-fx-border-color: #E4EAF3;" +
                "-fx-border-radius: 15;"
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }

    // ------------------------------------------
    // EXECUTION OVERVIEW
    // ------------------------------------------

    private VBox buildExecutionOverview(
            DashboardSummary summary
    ) {

        VBox panel = createPanel();

        Label heading = new Label("Execution Overview");

        heading.setStyle(
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #10213F;"
        );

        PieChart chart = new PieChart();

        chart.getData().addAll(

                new PieChart.Data(
                        "Passed",
                        summary.passed()
                ),

                new PieChart.Data(
                        "Failed",
                        summary.failed()
                ),

                new PieChart.Data(
                        "Blocked",
                        summary.blocked()
                )
        );

        chart.setLegendVisible(false);
        chart.setLabelsVisible(false);
        chart.setStartAngle(90);
        chart.setPrefSize(230, 230);

        Label percent = new Label(
                Math.round(summary.passRate()) + "%"
        );

        percent.setStyle(
                "-fx-font-size: 29px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #10213F;"
        );

        StackPane chartContainer = new StackPane(
                chart,
                percent
        );

        VBox legend = new VBox(17);

        legend.getChildren().addAll(
                legendItem(
                        "#10B98B",
                        "Passed",
                        summary.passed()
                ),
                legendItem(
                        "#ED5C61",
                        "Failed",
                        summary.failed()
                ),
                legendItem(
                        "#9B4FE8",
                        "Blocked",
                        summary.blocked()
                )
        );

        HBox content = new HBox(
                15,
                chartContainer,
                legend
        );

        content.setAlignment(Pos.CENTER);

        HBox.setHgrow(legend, Priority.ALWAYS);

        panel.getChildren().addAll(
                heading,
                content
        );

        VBox.setVgrow(panel, Priority.ALWAYS);

        return panel;
    }

    private HBox legendItem(
            String color,
            String title,
            long count
    ) {

        javafx.scene.shape.Circle circle =
                new javafx.scene.shape.Circle(5);

        circle.setFill(Color.web(color));

        Label name = new Label(title);

        name.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #42516B;"
        );

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label value = new Label(
                String.valueOf(count)
        );

        value.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #10213F;"
        );

        HBox row = new HBox(
                9,
                circle,
                name,
                spacer,
                value
        );

        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    // ------------------------------------------
    // RECENT ACTIVITY
    // ------------------------------------------

    private VBox buildRecentActivity(
            DashboardSummary summary
    ) {

        VBox panel = createPanel();

        HBox header = new HBox();

        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Recent Activity");

        title.setStyle(
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #10213F;"
        );

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button viewAll = new Button("View All →");

        viewAll.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #0865E8;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;"
        );

        viewAll.setOnAction(e ->
                navigator.navigateTo(Route.REPORTS)
        );

        header.getChildren().addAll(
                title,
                spacer,
                viewAll
        );

        VBox activityList = new VBox(13);

        List<ActivityItem> items =
                new ArrayList<>(summary.activities());

        if (items.isEmpty()) {

            Label empty = new Label(
                    "No recent activity available."
            );

            empty.setStyle(
                    "-fx-text-fill: #8995A9;"
            );

            activityList.getChildren().add(empty);

        } else {

            for (ActivityItem item : items) {

                activityList.getChildren().add(
                        activityRow(item)
                );
            }
        }

        VBox.setVgrow(activityList, Priority.ALWAYS);

        panel.getChildren().addAll(
                header,
                new Separator(),
                activityList
        );

        VBox.setVgrow(panel, Priority.ALWAYS);

        return panel;
    }

    private HBox activityRow(ActivityItem item) {

        Label icon = new Label(
                item.entityType() == null
                        ? "•"
                        : "●"
        );

        icon.setStyle(
                "-fx-text-fill: #0965E9;" +
                "-fx-font-size: 14px;"
        );

        String description = item.details() == null
                ? item.action()
                : item.details();

        Label details = new Label(
                description
        );

        details.setWrapText(true);

        details.setStyle(
                "-fx-text-fill: #243B61;" +
                "-fx-font-size: 12px;"
        );

        String user = item.userName() == null
                ? "System"
                : item.userName();

        Label owner = new Label(user);

        owner.setStyle(
                "-fx-text-fill: #8390A5;" +
                "-fx-font-size: 10px;"
        );

        Label time = new Label(
                timeAgo(item.createdAt())
        );

        time.setStyle(
                "-fx-text-fill: #8C98AA;" +
                "-fx-font-size: 10px;"
        );

        VBox text = new VBox(4, details, owner);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(
                10,
                icon,
                text,
                spacer,
                time
        );

        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    private String timeAgo(LocalDateTime dateTime) {

        if (dateTime == null) {
            return "";
        }

        Duration duration =
                Duration.between(dateTime, LocalDateTime.now());

        long minutes = Math.max(0, duration.toMinutes());

        if (minutes < 1) return "Just now";

        if (minutes < 60) {
            return minutes + "m ago";
        }

        long hours = duration.toHours();

        if (hours < 24) {
            return hours + "h ago";
        }

        return duration.toDays() + "d ago";
    }

    // ------------------------------------------
    // REUSABLE PANEL
    // ------------------------------------------

    private VBox createPanel() {

        VBox panel = new VBox(17);

        panel.setPadding(new Insets(21));

        panel.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: #E5EAF2;" +
                "-fx-border-radius: 16;"
        );

        return panel;
    }

    private void showDatabaseError(SQLException exception) {

        Label error = new Label(
                "Unable to load dashboard data: " +
                exception.getMessage()
        );

        error.setWrapText(true);

        error.setStyle(
                "-fx-text-fill: #C0392B;" +
                "-fx-font-size: 14px;"
        );

        root.getChildren().add(error);
    }
}