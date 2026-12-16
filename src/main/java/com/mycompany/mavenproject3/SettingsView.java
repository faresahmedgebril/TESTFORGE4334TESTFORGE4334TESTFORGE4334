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

public class SettingsView {

    private final SettingsService service;

    private User currentUser;

    public SettingsView(SettingsService service) {
        this.service = service;
    }

    public Node build() {

        currentUser = AppSession.getCurrentUser();

        BorderPane root = new BorderPane();

        root.setPadding(new Insets(25));

        root.setStyle("-fx-background-color: #F5F7FC;");

        Label title = new Label("Settings");

        title.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #10213F;"
        );

        Label subtitle = new Label(
                "Manage your account and preferences."
        );

        subtitle.setStyle(
                "-fx-text-fill: #718099;"
        );

        TabPane tabs = new TabPane();

        Tab profile = new Tab(
                "Profile",
                buildProfile()
        );

        Tab notifications = new Tab(
                "Notifications",
                buildNotifications()
        );

        Tab appearance = new Tab(
                "Appearance",
                buildAppearance()
        );

        Tab integrations = new Tab(
                "Integrations",
                buildIntegrations()
        );

        Tab about = new Tab(
                "About",
                buildAbout()
        );

        tabs.getTabs().addAll(
                profile,
                notifications,
                appearance,
                integrations,
                about
        );

        tabs.getTabs().forEach(tab ->
                tab.setClosable(false)
        );

        VBox container = new VBox(
                12,
                title,
                subtitle,
                tabs
        );

        VBox.setVgrow(tabs, Priority.ALWAYS);

        root.setCenter(container);

        try {
            loadSettings();
        } catch (SQLException e) {
            showError(e.getMessage());
        }

        return root;
    }

    private VBox buildProfile() {

        TextField fullName = new TextField(
                currentUser.getFullName()
        );

        TextField email = new TextField(
                currentUser.getEmail()
        );

        email.setEditable(false);

        TextField role = new TextField(
                currentUser.getGlobalRole()
        );

        role.setEditable(false);

        TextField avatar = new TextField(
                currentUser.getAvatarUrl() == null
                        ? ""
                        : currentUser.getAvatarUrl()
        );

        Button save = new Button("Save Profile");

        save.setOnAction(e -> {

            try {

                service.updateProfile(
                        currentUser.getUserId(),
                        fullName.getText(),
                        avatar.getText().isBlank()
                                ? null
                                : avatar.getText().trim()
                );

                currentUser.setFullName(
                        fullName.getText().trim()
                );

                currentUser.setAvatarUrl(
                        avatar.getText().trim()
                );

                showInfo("Profile updated.");

            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        VBox form = new VBox(
                15,
                labeledField("Full Name", fullName),
                labeledField("Email Address", email),
                labeledField("Role", role),
                labeledField("Avatar URL", avatar),
                save
        );

        form.setPadding(new Insets(25));

        return form;
    }

    private VBox buildNotifications() {

        CheckBox email = new CheckBox(
                "Email Notifications"
        );

        CheckBox desktop = new CheckBox(
                "Desktop Notifications"
        );

        Button save = new Button("Save Preferences");

        save.setOnAction(e -> saveSettings(
                getTheme(),
                email.isSelected(),
                desktop.isSelected(),
                getLanguage()
        ));

        notificationsEmail = email;
        notificationsDesktop = desktop;

        VBox box = new VBox(
                20,
                new Label("Notification Preferences"),
                email,
                desktop,
                save
        );

        box.setPadding(new Insets(25));

        return box;
    }

    private CheckBox notificationsEmail;
    private CheckBox notificationsDesktop;

    private ComboBox<String> themeBox;
    private ComboBox<String> languageBox;

    private String getTheme() {
        return themeBox == null ? "LIGHT" : themeBox.getValue();
    }

    private String getLanguage() {
        return languageBox == null ? "en" : languageBox.getValue();
    }

    private VBox buildAppearance() {

        themeBox = new ComboBox<>();

        themeBox.getItems().addAll(
                "LIGHT",
                "DARK",
                "SYSTEM"
        );

        themeBox.setValue("LIGHT");

        languageBox = new ComboBox<>();

        languageBox.getItems().addAll(
                "en",
                "ar"
        );

        languageBox.setValue("en");

        Button save = new Button("Save Preferences");

        save.setOnAction(e -> saveSettings(
                getTheme(),
                notificationsEmail != null &&
                        notificationsEmail.isSelected(),
                notificationsDesktop != null &&
                        notificationsDesktop.isSelected(),
                getLanguage()
        ));

        VBox box = new VBox(
                18,
                labeledField("Theme", themeBox),
                labeledField("Language", languageBox),
                save
        );

        box.setPadding(new Insets(25));

        return box;
    }

    private VBox buildIntegrations() {

        VBox box = new VBox(15);

        box.setPadding(new Insets(25));

        box.getChildren().addAll(
                new Label("Integration Management"),
                integrationCard("Jira", "Not connected"),
                integrationCard("GitHub", "Not connected"),
                integrationCard("Postman", "Not connected")
        );

        return box;
    }

    private VBox buildAbout() {

        Label app = new Label("TESTFORGE");

        app.setStyle(
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;"
        );

        VBox box = new VBox(
                12,
                app,
                new Label("Test Management System"),
                new Label("Version 1.0"),
                new Label("Built with Java 21, JavaFX and MySQL.")
        );

        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));

        return box;
    }

    private VBox integrationCard(
            String name,
            String status
    ) {

        Label title = new Label(name);

        title.setStyle("-fx-font-weight: bold;");

        Label state = new Label(status);

        VBox card = new VBox(8, title, state);

        card.setPadding(new Insets(15));

        card.setStyle(
                "-fx-background-color: #F3F6FC;" +
                "-fx-background-radius: 12;"
        );

        return card;
    }

    private VBox labeledField(
            String title,
            Control control
    ) {

        Label label = new Label(title);

        control.setMaxWidth(450);

        VBox box = new VBox(7, label, control);

        return box;
    }

    private void loadSettings() throws SQLException {

        UserSettings settings = service.get(
                currentUser.getUserId()
        );

        themeBox.setValue(settings.theme());

        languageBox.setValue(settings.language());

        notificationsEmail.setSelected(
                settings.emailNotifications()
        );

        notificationsDesktop.setSelected(
                settings.desktopNotifications()
        );
    }

    private void saveSettings(
            String theme,
            boolean email,
            boolean desktop,
            String language
    ) {

        try {

            service.save(
                    currentUser.getUserId(),
                    new UserSettings(
                            theme,
                            email,
                            desktop,
                            language
                    )
            );

            showInfo("Settings saved successfully.");

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setContentText(message);
        alert.showAndWait();
    }
}