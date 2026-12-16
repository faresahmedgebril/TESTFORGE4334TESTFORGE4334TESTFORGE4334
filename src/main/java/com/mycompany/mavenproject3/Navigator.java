package com.mycompany.mavenproject3;

import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

public class Navigator {

    private final StackPane host;
    private final Map<Route, Supplier<Node>> pages = new EnumMap<>(Route.class);
    private final ReadOnlyObjectWrapper<Route> currentRoute = new ReadOnlyObjectWrapper<>();

    public Navigator(StackPane host) {
        this.host = Objects.requireNonNull(host, "Navigation host is required.");
    }

    public void register(Route route, Supplier<Node> pageFactory) {
        pages.put(Objects.requireNonNull(route), Objects.requireNonNull(pageFactory));
    }

    public void navigateTo(Route route) {
        Supplier<Node> factory = pages.get(route);
        if (factory == null) {
            throw new IllegalArgumentException("Page is not registered: " + route);
        }

        Node page = Objects.requireNonNull(factory.get(), "Page factory returned null.");
        host.getChildren().setAll(page);
        currentRoute.set(route);
    }

    public StackPane getHost() {
        return host;
    }

    public Route getCurrentRoute() {
        return currentRoute.get();
    }

    public ReadOnlyObjectProperty<Route> currentRouteProperty() {
        return currentRoute.getReadOnlyProperty();
    }
}
