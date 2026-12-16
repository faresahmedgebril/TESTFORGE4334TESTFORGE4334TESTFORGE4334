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
import java.util.function.Consumer;

public class LoginView {

    private final AuthService authService;

    public LoginView(AuthService authService) {
        this.authService = authService;
    }

    public Node build(Consumer<User> onLogin) {

        BorderPane root = new BorderPane();

        root.setStyle("-fx-background-color: #071A38;");

        VBox branding = new VBox(18);

        branding.setAlignment(Pos.CENTER);

        branding.setPadding(new Insets(45));

        Label shield = new Label("🛡");

        shield.setStyle("-fx-font-size: 80px;");

        Label logo = new Label("TestForge");

        logo.setStyle(
                "-fx-font-size: 33px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Label slogan = new Label(
                "Build Better. Test Smarter."
        );

        slogan.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-text-fill: #C8D9F2;"
        );

        branding.getChildren().addAll(
                shield,
                logo,
                slogan
        );

        VBox loginPanel = new VBox(17);

        loginPanel.setAlignment(Pos.CENTER_LEFT);

        loginPanel.setMaxWidth(390);

        loginPanel.setPadding(new Insets(35));

        loginPanel.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 20;"
        );

        Label welcome = new Label("Welcome Back!");

        welcome.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #10213F;"
        );

        Label subtitle = new Label(
                "Sign in to your account"
        );

        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #758198;"
        );

        Label emailLabel = new Label("Email Address");

        TextField email = new TextField();

        email.setPromptText("you@domain.com");
        email.setPrefHeight(42);

        Label passwordLabel = new Label("Password");

        PasswordField password = new PasswordField();

        password.setPromptText("Enter your password");
        password.setPrefHeight(42);

        CheckBox remember = new CheckBox("Remember email");

        Hyperlink forgot = new Hyperlink(
                "Forgot Password?"
        );

        HBox options = new HBox(10, remember, forgot);

        options.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(forgot, Priority.ALWAYS);

        forgot.setOnAction(e -> {

            Alert alert = new Alert(
                    Alert.AlertType.INFORMATION
            );

            alert.setHeaderText("Password Recovery");

            alert.setContentText(
                    "Contact your system administrator to reset your account."
            );

            alert.showAndWait();
        });

        Button signIn = new Button("Sign In");

        signIn.setMaxWidth(Double.MAX_VALUE);

        signIn.setPrefHeight(45);

        signIn.setStyle(
                "-fx-background-color: #0865E8;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 9;" +
                "-fx-cursor: hand;"
        );

        Label error = new Label();

        error.setWrapText(true);

        error.setStyle(
                "-fx-text-fill: #D43F3F;" +
                "-fx-font-size: 12px;"
        );

        signIn.setOnAction(e -> {

            signIn.setDisable(true);
            error.setText("");

            try {

                User user = authService.login(
                        email.getText(),
                        password.getText()
                );

                onLogin.accept(user);

            } catch (IllegalArgumentException ex) {

                error.setText(ex.getMessage());

            } catch (SQLException ex) {

                error.setText(
                        "Database connection failed: " +
                        ex.getMessage()
                );

            } finally {

                signIn.setDisable(false);
            }
        });

        Label contact = new Label(
                "Don't have an account? Contact Admin"
        );

        contact.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #758198;"
        );

        loginPanel.getChildren().addAll(
                welcome,
                subtitle,
                emailLabel,
                email,
                passwordLabel,
                password,
                options,
                signIn,
                error,
                contact
        );

        HBox center = new HBox(
                50,
                branding,
                loginPanel
        );

        center.setAlignment(Pos.CENTER);

        HBox.setHgrow(branding, Priority.ALWAYS);

        StackPane content = new StackPane(center);

        content.setPadding(new Insets(45));

        root.setCenter(content);

        return root;
    }
}