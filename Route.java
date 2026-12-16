/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

public enum Route {

    HOME("Home", "⌂"),
    PROJECTS("Projects", "▣"),
    REQUIREMENTS("Requirements", "▤"),
    TEST_SUITES("Test Suites", "▱"),
    TEST_CASES("Test Cases", "☑"),
    TEST_RUNS("Test Runs", "▷"),
    DEFECTS("Defects", "🐞"),
    REPORTS("Reports", "▥"),
    TEAM("Team", "♟"),
    SETTINGS("Settings", "⚙");

    private final String title;
    private final String icon;

    Route(String title, String icon) {
        this.title = title;
        this.icon = icon;
    }

    public String getTitle() {
        return title;
    }

    public String getIcon() {
        return icon;
    }
}