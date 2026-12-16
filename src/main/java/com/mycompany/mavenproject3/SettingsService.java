/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;



import java.sql.SQLException;

public class SettingsService {

    private final SettingsRepository repository;

    public SettingsService(SettingsRepository repository) {
        this.repository = repository;
    }

    public UserSettings get(long userId) throws SQLException {
        return repository.get(userId);
    }

    public void updateProfile(
            long userId,
            String fullName,
            String avatarUrl
    ) throws SQLException {

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "Full name is required."
            );
        }

        repository.updateProfile(
                userId,
                fullName.trim(),
                avatarUrl
        );
    }

    public void save(
            long userId,
            UserSettings settings
    ) throws SQLException {

        repository.save(userId, settings);
    }
}