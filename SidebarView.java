/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;



import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;
import javafx.scene.layout.Priority;

public class SidebarView {

    private final Navigator navigator;

    private final Map<Route, Button> buttons =
            new EnumMap<>(Route.class);

    public SidebarView(Navigator navigator) {
        this.navigator = navigator;
    }

    public Node build() {

        VBox sidebar = new VBox(9);

        sidebar.setPrefWidth(225);
        sidebar.setMinWidth(225);

        sidebar.setPadding(
                new Insets(24, 13, 18, 13)
        );

        sidebar.setStyle(
                "-fx-background-color: #071A38;"
        );

        Label logo = new Label("🛡 TestForge");

        logo.setStyle(
                "-fx-font-size: 23px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        logo.setPadding(
                new Insets(5, 5, 25, 9)
        );

        sidebar.getChildren().add(logo);

        for (Route route : Route.values()) {

            Button button = new Button(
                    route.getIcon() + "    " + route.getTitle()
            );

            button.setMaxWidth(Double.MAX_VALUE);
            button.setPrefHeight(43);

            button.setAlignment(Pos.CENTER_LEFT);

            button.setStyle(buttonStyle(false));

            button.setOnAction(e ->
                    navigator.navigateTo(route)
            );

            buttons.put(route, button);

            sidebar.getChildren().add(button);
        }

        navigator.currentRouteProperty().addListener(
                (obs, oldRoute, newRoute) ->
                        updateSelection(newRoute)
        );

        updateSelection(navigator.getCurrentRoute());

        Region spacer = new Region();

        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox promo = new VBox(9);

        promo.setAlignment(Pos.CENTER);

        promo.setPadding(new Insets(17));

        promo.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #123C78, #061B3C);" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: #24549A;" +
                "-fx-border-radius: 16;"
        );

        Label rocket = new Label("🚀");

        rocket.setStyle("-fx-font-size: 36px;");

        Label brand = new Label("TestForge");

        brand.setStyle(
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Label slogan = new Label(
                "Build Better. Test Smarter."
        );

        slogan.setStyle(
                "-fx-font-size: 10px;" +
                "-fx-text-fill: #CBDCF5;"
        );

        promo.getChildren().addAll(
                rocket,
                brand,
                slogan
        );

        sidebar.getChildren().addAll(
                spacer,
                promo
        );

        return sidebar;
    }

    private void updateSelection(Route selected) {

        buttons.forEach((route, button) -> {

            button.setStyle(
                    buttonStyle(route == selected)
            );
        });
    }

    private String buttonStyle(boolean selected) {

        if (selected) {

            return
                    "-fx-background-color: #0865E8;" +
                    "-fx-text-fill: white;" +
                    "-fx-background-radius: 9;" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 13px;" +
                    "-fx-cursor: hand;";
        }

        return
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #DCE7F8;" +
                "-fx-background-radius: 9;" +
                "-fx-font-size: 13px;" +
                "-fx-cursor: hand;";
    }
}