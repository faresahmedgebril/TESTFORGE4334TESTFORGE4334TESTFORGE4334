/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import java.sql.SQLException;
import java.util.List;

public interface ProjectService {

    List<Project> getAll() throws SQLException;

    List<Project> search(String query) throws SQLException;

    Project create(
            String name,
            String description
    ) throws SQLException;

    void changeStatus(
            long id,
            ProjectStatus status
    ) throws SQLException;

    List<Project> sortByDefects() throws SQLException;

    boolean undo() throws SQLException;
}