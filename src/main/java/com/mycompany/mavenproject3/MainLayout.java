package com.mycompany.mavenproject3;

import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import java.util.Objects;

public class MainLayout {

    private final Navigator navigator;
    private final Runnable logoutAction;
    private final GlobalSearchService globalSearchService;
    private final NotificationService notificationService;

    public MainLayout(
            Navigator navigator,
            Runnable logoutAction,
            GlobalSearchService globalSearchService,
            NotificationService notificationService
    ) {
        this.navigator = Objects.requireNonNull(navigator);
        this.logoutAction = Objects.requireNonNull(logoutAction);
        this.globalSearchService = Objects.requireNonNull(globalSearchService);
        this.notificationService = Objects.requireNonNull(notificationService);
    }

    public Node build() {
        BorderPane root = new BorderPane();
        StackPane contentHost = navigatorHost();

        root.setLeft(new SidebarView(navigator).build());

        BorderPane content = new BorderPane();
        content.setTop(new TopBarView(
                navigator,
                logoutAction,
                globalSearchService,
                notificationService
        ).build());
        content.setCenter(contentHost);

        root.setCenter(content);
        root.setStyle("-fx-background-color: #F5F7FC;");
        return root;
    }

    private StackPane navigatorHost() {
        return NavigatorHost.getHost(navigator);
    }
}
