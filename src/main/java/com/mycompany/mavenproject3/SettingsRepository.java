/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import java.sql.SQLException;

public interface SettingsRepository {

    UserSettings get(long userId) throws SQLException;

    void updateProfile(
            long userId,
            String fullName,
            String avatarUrl
    ) throws SQLException;

    void save(long userId, UserSettings settings)
            throws SQLException;
}
