/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;



import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class AdminBootstrap {

    public static void main(String[] args) {

        try (
                Scanner scanner = new Scanner(System.in);
                Connection con = DatabaseConnection.getConnection()
        ) {

            String countSql = "SELECT COUNT(*) FROM users";

            try (
                    PreparedStatement ps =
                            con.prepareStatement(countSql);

                    ResultSet rs = ps.executeQuery()
            ) {

                rs.next();

                if (rs.getLong(1) > 0) {

                    System.out.println(
                            "An account already exists. " +
                            "Bootstrap cancelled."
                    );

                    return;
                }
            }

            System.out.print("Full Name: ");

            String name = scanner.nextLine().trim();

            System.out.print("Email: ");

            String email = scanner.nextLine().trim();

            System.out.print("Password (minimum 8 characters): ");

            String password = scanner.nextLine();

            String hash = PasswordHasher.hash(password);

            String insertSql = """
                INSERT INTO users (
                    full_name,
                    email,
                    password_hash,
                    global_role,
                    account_status
                )
                VALUES (?, ?, ?, 'ADMIN', 'ACTIVE')
                """;

            try (
                    PreparedStatement ps =
                            con.prepareStatement(insertSql)
            ) {

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, hash);

                ps.executeUpdate();
            }

            System.out.println(
                    "Initial Admin account created successfully."
            );

        } catch (Exception e) {

            System.err.println(
                    "Admin creation failed: " + e.getMessage()
            );
        }
    }
}