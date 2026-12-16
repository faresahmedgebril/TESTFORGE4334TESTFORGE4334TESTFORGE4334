package com.mycompany.mavenproject3;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class NotificationService {

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Notification repository is required.");
    }

    public List<NotificationItem> getRecentNotifications(long userId) throws SQLException {
        return repository.findRecent(userId);
    }

    public long getUnreadCount(long userId) throws SQLException {
        return repository.countUnread(userId);
    }

    public void markAsRead(long notificationId, long userId) throws SQLException {
        if (notificationId <= 0 || userId <= 0) {
            throw new IllegalArgumentException("Notification and user IDs must be positive.");
        }
        repository.markRead(notificationId, userId);
    }
}
