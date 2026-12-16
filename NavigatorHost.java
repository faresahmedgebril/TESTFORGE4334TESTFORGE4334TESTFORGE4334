/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import javafx.scene.layout.StackPane;

class NavigatorHost {

    static StackPane getHost(Navigator navigator) {
        if (navigator == null) {
            throw new IllegalArgumentException("Navigator cannot be null.");
        }
        return navigator.getHost();
    }
}