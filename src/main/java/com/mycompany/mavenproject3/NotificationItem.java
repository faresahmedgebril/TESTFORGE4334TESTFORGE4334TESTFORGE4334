package com.mycompany.mavenproject3;

import java.time.LocalDateTime;

public record NotificationItem(
        long id,
        String title,
        String message,
        String type,
        boolean read,
        LocalDateTime createdAt
) {
    @Override
    public String toString() {
        return title + " — " + message;
    }
}
