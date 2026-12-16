/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

public class MainLayout {

    private final Navigator navigator;

    private final Runnable logoutAction;

    public MainLayout(
            Navigator navigator,
            Runnable logoutAction
    ) {

        this.navigator = navigator;
        this.logoutAction = logoutAction;
    }

    public Node build() {

        BorderPane root = new BorderPane();

        StackPane contentHost = navigatorHost();

        root.setLeft(
                new SidebarView(navigator).build()
        );

        BorderPane content = new BorderPane();

        content.setTop(
                new TopBarView(logoutAction).build()
        );

        content.setCenter(contentHost);

        root.setCenter(content);

        root.setStyle(
                "-fx-background-color: #F5F7FC;"
        );

        return root;
    }

    private StackPane navigatorHost() {

        return NavigatorHost.getHost(navigator);
    }
}