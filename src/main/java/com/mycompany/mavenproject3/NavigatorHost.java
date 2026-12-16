package com.mycompany.mavenproject3;

import javafx.scene.layout.StackPane;

import java.util.Objects;

final class NavigatorHost {

    private NavigatorHost() {
    }

    static StackPane getHost(Navigator navigator) {
        return Objects.requireNonNull(navigator, "Navigator is required.").getHost();
    }
}
