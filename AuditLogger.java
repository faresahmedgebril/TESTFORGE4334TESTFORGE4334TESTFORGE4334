/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import java.sql.Connection;
import java.sql.PreparedStatement;

public final class AuditLogger {

    private AuditLogger() {
    }

    public static void log(
            String action,
            String entityType,
            Long entityId,
            String details
    ) {

        String sql = """
            INSERT INTO audit_logs (
                user_id,
                action,
                entity_type,
                entity_id,
                details
            )
            VALUES (?, ?, ?, ?, ?)
            """;

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            if (AppSession.isLoggedIn()) {

                ps.setLong(
                        1,
                        AppSession.getCurrentUser().getUserId()
                );

            } else {
                ps.setNull(1, java.sql.Types.BIGINT);
            }

            ps.setString(2, action);
            ps.setString(3, entityType);

            if (entityId == null) {
                ps.setNull(4, java.sql.Types.BIGINT);
            } else {
                ps.setLong(4, entityId);
            }

            ps.setString(5, details);

            ps.executeUpdate();

        } catch (Exception e) {

            // Logging failure must not hide the original operation.
            System.err.println(
                    "Audit logging failed: " + e.getMessage()
            );
        }
    }
}