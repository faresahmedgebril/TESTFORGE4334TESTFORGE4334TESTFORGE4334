package com.mycompany.mavenproject3;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TopBarView {

    private final Navigator navigator;
    private final Runnable logoutAction;
    private final GlobalSearchService globalSearchService;
    private final NotificationService notificationService;
    private Button notificationsButton;

    public TopBarView(
            Navigator navigator,
            Runnable logoutAction,
            GlobalSearchService globalSearchService,
            NotificationService notificationService
    ) {
        this.navigator = navigator;
        this.logoutAction = logoutAction;
        this.globalSearchService = globalSearchService;
        this.notificationService = notificationService;
    }

    public Node build() {
        HBox topBar = new HBox(18);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(14, 25, 14, 25));
        topBar.setPrefHeight(72);
        topBar.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: transparent transparent #E3EAF3 transparent;"
        );

        TextField search = new TextField();
        search.setPromptText("Search projects, requirements, test cases and defects...");
        search.setPrefWidth(390);
        search.setStyle(
                "-fx-background-color: #F5F7FB;" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: #E1E7F0;" +
                "-fx-border-radius: 22;" +
                "-fx-padding: 10 15 10 15;"
        );
        search.setOnAction(event -> runSearch(search.getText()));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        notificationsButton = new Button("♧");
        notificationsButton.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-font-size: 19px;" +
                "-fx-cursor: hand;"
        );
        notificationsButton.setOnAction(event -> showNotifications());
        refreshUnreadCount();

        User user = AppSession.getCurrentUser();
        Label avatar = new Label(getInitials(user == null ? null : user.getFullName()));
        avatar.setMinSize(40, 40);
        avatar.setAlignment(Pos.CENTER);
        avatar.setStyle(
                "-fx-background-color: #DDEBFF;" +
                "-fx-text-fill: #0758C9;" +
                "-fx-background-radius: 50;" +
                "-fx-font-weight: bold;"
        );

        VBox profile = new VBox(3);
        Label name = new Label(user == null ? "User" : user.getFullName());
        name.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #10213F;");
        Label role = new Label(user == null ? "" : user.getGlobalRole().replace("_", " "));
        role.setStyle("-fx-font-size: 10px; -fx-text-fill: #748197;");
        profile.getChildren().addAll(name, role);

        MenuButton accountMenu = new MenuButton("⌄");
        MenuItem logout = new MenuItem("Logout");
        logout.setOnAction(event -> logoutAction.run());
        accountMenu.getItems().add(logout);
        accountMenu.setStyle("-fx-background-color: transparent; -fx-font-size: 16px;");

        topBar.getChildren().addAll(search, spacer, notificationsButton, avatar, profile, accountMenu);
        return topBar;
    }

    private void runSearch(String query) {
        try {
            List<SearchResult> results = globalSearchService.search(query);
            if (results.isEmpty()) {
                showInfo("No matching records were found.");
                return;
            }

            Dialog<SearchResult> dialog = new Dialog<>();
            dialog.setTitle("Global Search");
            dialog.setHeaderText(results.size() + " matching records");
            ButtonType openButton = new ButtonType("Open", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(openButton, ButtonType.CANCEL);

            ListView<SearchResult> list = new ListView<>(
                    FXCollections.observableArrayList(results)
            );
            list.setPrefSize(620, 360);
            list.setCellFactory(view -> new ListCell<>() {
                @Override
                protected void updateItem(SearchResult item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.type() + "  •  " + item.title()
                                + System.lineSeparator() + item.description());
                    }
                }
            });
            dialog.getDialogPane().setContent(list);
            dialog.setResultConverter(button -> button == openButton
                    ? list.getSelectionModel().getSelectedItem()
                    : null);
            Optional<SearchResult> selected = dialog.showAndWait();
            selected.ifPresent(result -> navigator.navigateTo(result.route()));
        } catch (SQLException exception) {
            showError("Search failed: " + exception.getMessage());
        }
    }

    private void showNotifications() {
        User user = AppSession.getCurrentUser();
        if (user == null) {
            return;
        }

        try {
            List<NotificationItem> items = notificationService.getRecentNotifications(user.getUserId());
            if (items.isEmpty()) {
                showInfo("You have no notifications.");
                return;
            }

            ChoiceDialog<NotificationItem> dialog = new ChoiceDialog<>(items.get(0), items);
            dialog.setTitle("Notifications");
            dialog.setHeaderText("Recent notifications");
            dialog.setContentText("Unread: " + notificationService.getUnreadCount(user.getUserId())
                    + System.lineSeparator() + "Choose a notification to mark it as read.");
            Optional<NotificationItem> selected = dialog.showAndWait();
            if (selected.isPresent()) {
                NotificationItem item = selected.get();
                if (!item.read()) {
                    notificationService.markAsRead(item.id(), user.getUserId());
                }
                refreshUnreadCount();
                showInfo(item.title() + System.lineSeparator() + System.lineSeparator() + item.message());
            }
        } catch (SQLException exception) {
            showError("Notifications could not be loaded: " + exception.getMessage());
        }
    }

    private void refreshUnreadCount() {
        User user = AppSession.getCurrentUser();
        if (user == null || notificationsButton == null) {
            return;
        }
        try {
            long unread = notificationService.getUnreadCount(user.getUserId());
            notificationsButton.setText(unread == 0 ? "♧" : "♧ " + unread);
        } catch (SQLException exception) {
            notificationsButton.setText("♧");
            notificationsButton.setTooltip(new Tooltip("Notification count is unavailable."));
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("TESTFORGE");
        alert.setHeaderText("Operation failed");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("TESTFORGE");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String getInitials(String name) {
        if (name == null || name.isBlank()) {
            return "U";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }
}
