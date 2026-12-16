/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface ModuleRepository {

    List<Map<String, Object>> findRows(Route route)
            throws SQLException;

    void create(
            Route route,
            Map<String, String> values
    ) throws SQLException;

    void delete(
            Route route,
            long id
    ) throws SQLException;
}