/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import java.sql.SQLException;
import java.util.Optional;

public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User login(
            String email,
            String password
    ) throws SQLException {

        if (email == null || email.isBlank()
                || password == null || password.isEmpty()) {

            throw new IllegalArgumentException(
                    "Email and password are required."
            );
        }

        String normalizedEmail =
                email.trim().toLowerCase();

        Optional<String> storedHash =
                userRepository.findPasswordHash(normalizedEmail);

        if (storedHash.isEmpty() ||
                !PasswordHasher.verify(password, storedHash.get())) {

            throw new IllegalArgumentException(
                    "Invalid email or password."
            );
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Account not found."
                        )
                );

        if (!"ACTIVE".equals(user.getAccountStatus())) {
            throw new IllegalArgumentException(
                    "Your account is disabled."
            );
        }

        return user;
    }
}