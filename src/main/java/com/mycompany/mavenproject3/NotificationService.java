/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificationService {

    private final Object notificationRepository;

    public NotificationService(Object notificationRepository) {
        if (notificationRepository == null) throw new IllegalArgumentException("Notification repository cannot be null.");
        this.notificationRepository = notificationRepository;
    }

    public List<Object> getNotifications() throws SQLException {
        return asObjects(loadNotifications());
    }

    public List<Object> getNotifications(long userId) throws SQLException {
        Object result = ServiceAccess.invokeOptional(
                notificationRepository,
                new String[]{"getNotifications", "findNotificationsByUser", "findByUserId", "getByUserId", "findAllByUserId"},
                userId
        );
        if (result == ServiceAccess.NOT_FOUND) return getNotifications();
        return asObjects(result);
    }

    public List<Object> getRecentNotifications() throws SQLException {
        Object result = ServiceAccess.invokeOptional(
                notificationRepository,
                new String[]{"getRecentNotifications", "findRecentNotifications", "getLatestNotifications"}
        );
        return result == ServiceAccess.NOT_FOUND ? getNotifications() : asObjects(result);
    }

    public List<Object> getUnreadNotifications() throws SQLException {
        Object result = ServiceAccess.invokeOptional(
                notificationRepository,
                new String[]{"getUnreadNotifications", "findUnreadNotifications", "findUnread"}
        );
        if (result != ServiceAccess.NOT_FOUND) return asObjects(result);

        List<Object> unread = new ArrayList<>();
        for (Object notification : getNotifications()) {
            Object read = ServiceAccess.read(notification, "read", "isRead", "readStatus", "seen");
            Object status = ServiceAccess.read(notification, "status", "notificationStatus");
            boolean isRead = Boolean.TRUE.equals(read)
                    || "READ".equalsIgnoreCase(String.valueOf(status))
                    || "true".equalsIgnoreCase(String.valueOf(read));
            if (!isRead) unread.add(notification);
        }
        return unread;
    }

    public int getUnreadCount() throws SQLException {
        Object result = ServiceAccess.invokeOptional(
                notificationRepository,
                new String[]{"getUnreadCount", "countUnreadNotifications", "countUnread", "getUnreadNotificationCount"}
        );
        if (result != ServiceAccess.NOT_FOUND && result != null) return (int) ServiceAccess.longValue(result);
        return getUnreadNotifications().size();
    }

    public int getUnreadCount(long userId) throws SQLException {
        Object result = ServiceAccess.invokeOptional(
                notificationRepository,
                new String[]{"getUnreadCount", "countUnreadNotifications", "countUnread", "getUnreadNotificationCount"},
                userId
        );
        if (result != ServiceAccess.NOT_FOUND && result != null) return (int) ServiceAccess.longValue(result);
        return getUnreadNotifications().size();
    }

    public void markAsRead(long notificationId) throws SQLException {
        Object result = ServiceAccess.invokeOptional(
                notificationRepository,
                new String[]{"markAsRead", "markNotificationAsRead", "setRead", "updateReadStatus"},
                notificationId
        );
        if (result == ServiceAccess.NOT_FOUND) {
            throw new SQLException("Notification repository does not provide a mark-as-read method.");
        }
    }

    public void markAsRead(int notificationId) throws SQLException {
        markAsRead((long) notificationId);
    }

    public void markNotificationAsRead(long notificationId) throws SQLException {
        markAsRead(notificationId);
    }

    public void markAllAsRead() throws SQLException {
        Object result = ServiceAccess.invokeOptional(
                notificationRepository,
                new String[]{"markAllAsRead", "markAllNotificationsAsRead", "markAllRead"}
        );
        if (result == ServiceAccess.NOT_FOUND) {
            for (Object notification : getUnreadNotifications()) {
                Object id = ServiceAccess.read(notification, "notificationId", "id");
                if (id != null) markAsRead(ServiceAccess.longValue(id));
            }
        }
    }

    public void markAllNotificationsAsRead() throws SQLException {
        markAllAsRead();
    }

    public void deleteNotification(long notificationId) throws SQLException {
        Object result = ServiceAccess.invokeOptional(
                notificationRepository,
                new String[]{"deleteNotification", "removeNotification", "deleteById"},
                notificationId
        );
        if (result == ServiceAccess.NOT_FOUND) {
            throw new SQLException("Notification repository does not provide a delete method.");
        }
    }

    public void createNotification(String title, String message) throws SQLException {
        Object result = ServiceAccess.invokeOptional(
                notificationRepository,
                new String[]{"createNotification", "addNotification", "saveNotification"},
                title,
                message
        );
        if (result == ServiceAccess.NOT_FOUND) {
            throw new SQLException("Notification repository does not provide createNotification(title, message).");
        }
    }

    private Object loadNotifications() throws SQLException {
        Object result = ServiceAccess.invokeOptional(
                notificationRepository,
                new String[]{"getNotifications", "getRecentNotifications", "findAllNotifications", "findAll", "getAll"}
        );
        return result == ServiceAccess.NOT_FOUND ? List.of() : result;
    }

    private List<Object> asObjects(Object value) {
        return new ArrayList<>(ServiceAccess.asList(value));
    }
}

