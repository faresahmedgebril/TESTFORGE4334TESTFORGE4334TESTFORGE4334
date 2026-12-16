/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;



import java.sql.*;

public class JdbcSettingsRepository implements SettingsRepository {

    @Override
    public UserSettings get(long userId)
            throws SQLException {

        String sql = """
            SELECT
                COALESCE(s.theme, 'LIGHT') AS theme,
                COALESCE(s.email_notifications, TRUE) AS email_notifications,
                COALESCE(s.desktop_notifications, TRUE) AS desktop_notifications,
                COALESCE(s.language, 'en') AS language

            FROM users u

            LEFT JOIN user_settings s
                ON s.user_id = u.user_id

            WHERE u.user_id = ?
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException("User not found.");
                }

                return new UserSettings(
                        rs.getString("theme"),
                        rs.getBoolean("email_notifications"),
                        rs.getBoolean("desktop_notifications"),
                        rs.getString("language")
                );
            }
        }
    }

    @Override
    public void updateProfile(
            long userId,
            String fullName,
            String avatarUrl
    ) throws SQLException {

        String sql = """
            UPDATE users
            SET full_name = ?,
                avatar_url = ?
            WHERE user_id = ?
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, fullName);
            ps.setString(2, avatarUrl);
            ps.setLong(3, userId);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("User not found.");
            }
        }
    }

    @Override
    public void save(
            long userId,
            UserSettings settings
    ) throws SQLException {

        String sql = """
            INSERT INTO user_settings (
                user_id,
                theme,
                email_notifications,
                desktop_notifications,
                language
            )
            VALUES (?, ?, ?, ?, ?)

            ON DUPLICATE KEY UPDATE
                theme = VALUES(theme),
                email_notifications = VALUES(email_notifications),
                desktop_notifications = VALUES(desktop_notifications),
                language = VALUES(language)
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setLong(1, userId);
            ps.setString(2, settings.theme());
            ps.setBoolean(3, settings.emailNotifications());
            ps.setBoolean(4, settings.desktopNotifications());
            ps.setString(5, settings.language());

            ps.executeUpdate();
        }
    }
}