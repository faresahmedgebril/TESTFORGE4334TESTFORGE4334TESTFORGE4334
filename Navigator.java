/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public class Navigator {

    private final StackPane host;

    private final Map<Route, Supplier<Node>> pages =
            new EnumMap<>(Route.class);

    private final ReadOnlyObjectWrapper<Route> currentRoute =
            new ReadOnlyObjectWrapper<>();

    public Navigator(StackPane host) {
        if (host == null) {
            throw new IllegalArgumentException("Navigation host cannot be null.");
        }
        this.host = host;
    }

    StackPane getHost() {
        return host;
    }

    public void register(
            Route route,
            Supplier<Node> page
    ) {
        if (route == null || page == null) {
            throw new IllegalArgumentException("Route and page factory cannot be null.");
        }
        pages.put(route, page);
    }

    public void navigateTo(Route route) {

        Supplier<Node> factory = pages.get(route);

        if (factory == null) {
            throw new IllegalArgumentException(
                    "Page is not registered: " + route
            );
        }

        Node page = factory.get();

        if (page == null) {
            throw new IllegalStateException(
                    "Page factory returned null for route: " + route
            );
        }

        host.getChildren().setAll(page);

        currentRoute.set(route);
    }

    public Route getCurrentRoute() {
        return currentRoute.get();
    }

    public ReadOnlyObjectProperty<Route> currentRouteProperty() {
        return currentRoute.getReadOnlyProperty();
    }
}