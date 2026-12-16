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

public class TopBarView {

    private final Runnable logoutAction;

    public TopBarView(Runnable logoutAction) {
        this.logoutAction = logoutAction;
    }

    public Node build() {

        HBox topBar = new HBox(18);

        topBar.setAlignment(Pos.CENTER_LEFT);

        topBar.setPadding(
                new Insets(14, 25, 14, 25)
        );

        topBar.setPrefHeight(72);

        topBar.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: transparent transparent #E3EAF3 transparent;"
        );

        TextField search = new TextField();

        search.setPromptText("Search anything...");
        search.setPrefWidth(390);

        search.setStyle(
                "-fx-background-color: #F5F7FB;" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: #E1E7F0;" +
                "-fx-border-radius: 22;" +
                "-fx-padding: 10 15 10 15;"
        );

        search.setOnAction(e -> {

            Alert alert = new Alert(Alert.AlertType.INFORMATION);

            alert.setHeaderText("Global Search");

            alert.setContentText(
                    "Global search will search across projects, " +
                    "requirements, test cases and defects."
            );

            alert.showAndWait();
        });

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button notifications = new Button("♧");

        notifications.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-font-size: 22px;" +
                "-fx-cursor: hand;"
        );

        notifications.setOnAction(e -> {

            Alert alert = new Alert(
                    Alert.AlertType.INFORMATION
            );

            alert.setTitle("Notifications");

            alert.setHeaderText("Notifications");

            alert.setContentText(
                    "Your notifications are managed in TESTFORGE."
            );

            alert.showAndWait();
        });

        User user = AppSession.getCurrentUser();

        Label avatar = new Label(
                getInitials(user.getFullName())
        );

        avatar.setMinSize(40, 40);

        avatar.setAlignment(Pos.CENTER);

        avatar.setStyle(
                "-fx-background-color: #DDEBFF;" +
                "-fx-text-fill: #0758C9;" +
                "-fx-background-radius: 50;" +
                "-fx-font-weight: bold;"
        );

        VBox profile = new VBox(3);

        Label name = new Label(user.getFullName());

        name.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #10213F;"
        );

        Label role = new Label(
                user.getGlobalRole().replace("_", " ")
        );

        role.setStyle(
                "-fx-font-size: 10px;" +
                "-fx-text-fill: #748197;"
        );

        profile.getChildren().addAll(name, role);

        MenuButton accountMenu = new MenuButton("⌄");

        MenuItem logout = new MenuItem("Logout");

        logout.setOnAction(e -> logoutAction.run());

        accountMenu.getItems().add(logout);

        accountMenu.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-font-size: 16px;"
        );

        topBar.getChildren().addAll(
                search,
                spacer,
                notifications,
                avatar,
                profile,
                accountMenu
        );

        return topBar;
    }

    private String getInitials(String name) {

        if (name == null || name.isBlank()) {
            return "U";
        }

        String[] parts = name.trim().split("\\s+");

        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }

        return (
                parts[0].substring(0, 1) +
                parts[parts.length - 1].substring(0, 1)
        ).toUpperCase();
    }
}