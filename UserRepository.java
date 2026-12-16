/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import java.sql.SQLException;
import java.util.Optional;

public interface UserRepository {

    Optional<User> findByEmail(String email)
            throws SQLException;

    Optional<String> findPasswordHash(String email)
            throws SQLException;
}