/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.mavenproject3;


import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ProjectRepository {

    List<Project> findAll() throws SQLException;

    Optional<Project> findById(long id) throws SQLException;

    Project create(
            String projectKey,
            String name,
            String description,
            String status,
            long createdBy
    ) throws SQLException;

    void update(Project project) throws SQLException;

    void updateStatus(long id, String status) throws SQLException;

    void delete(long id) throws SQLException;
}