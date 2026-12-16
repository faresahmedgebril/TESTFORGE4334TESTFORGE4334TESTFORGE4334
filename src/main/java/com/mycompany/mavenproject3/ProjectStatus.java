/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

public enum ProjectStatus {
    ACTIVE,
    IN_PROGRESS,
    ON_HOLD,
    COMPLETED,
    ARCHIVED;

    public String displayName() {
        return switch (this) {
            case ACTIVE -> "Active";
            case IN_PROGRESS -> "In Progress";
            case ON_HOLD -> "On Hold";
            case COMPLETED -> "Completed";
            case ARCHIVED -> "Archived";
        };
    }
}
