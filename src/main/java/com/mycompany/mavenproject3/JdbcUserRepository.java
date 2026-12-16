/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import java.sql.*;
import java.util.Optional;

public class JdbcUserRepository implements UserRepository {

    @Override
    public Optional<User> findByEmail(String email)
            throws SQLException {

        String sql = """
            SELECT user_id, full_name, email,
                   global_role, account_status, avatar_url
            FROM users
            WHERE email = ?
            LIMIT 1
            """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, email);

            try (ResultSet rs = statement.executeQuery()) {

                if (!rs.next()) {
                    return Optional.empty();
                }

                return Optional.of(new User(
                        rs.getLong("user_id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("global_role"),
                        rs.getString("account_status"),
                        rs.getString("avatar_url")
                ));
            }
        }
    }

    @Override
    public Optional<String> findPasswordHash(String email)
            throws SQLException {

        String sql = """
            SELECT password_hash
            FROM users
            WHERE email = ?
            LIMIT 1
            """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, email);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(rs.getString("password_hash"));
                }

                return Optional.empty();
            }
        }
    }
}