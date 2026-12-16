/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcNotificationRepository
        implements NotificationRepository {

    @Override
    public List<NotificationItem> findRecent(long userId)
            throws SQLException {

        List<NotificationItem> result = new ArrayList<>();

        String sql = """
            SELECT
                notification_id,
                title,
                message,
                notification_type,
                is_read,
                created_at

            FROM notifications

            WHERE user_id = ?

            ORDER BY created_at DESC

            LIMIT 20
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Timestamp timestamp =
                            rs.getTimestamp("created_at");

                    result.add(new NotificationItem(
                            rs.getLong("notification_id"),
                            rs.getString("title"),
                            rs.getString("message"),
                            rs.getString("notification_type"),
                            rs.getBoolean("is_read"),
                            timestamp.toLocalDateTime()
                    ));
                }
            }
        }

        return result;
    }

    @Override
    public long countUnread(long userId)
            throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM notifications
            WHERE user_id = ?
            AND is_read = FALSE
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                rs.next();

                return rs.getLong(1);
            }
        }
    }

    @Override
    public void markRead(
            long notificationId,
            long userId
    ) throws SQLException {

        String sql = """
            UPDATE notifications

            SET is_read = TRUE

            WHERE notification_id = ?
            AND user_id = ?
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, notificationId);
            ps.setLong(2, userId);

            ps.executeUpdate();
        }
    }
}