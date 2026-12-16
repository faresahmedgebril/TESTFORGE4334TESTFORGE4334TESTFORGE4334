/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ModuleService {

    private final ModuleRepository repository;

    public ModuleService(ModuleRepository repository) {
        this.repository = repository;
        
    }
    
    public List<Map<String, Object>> getRows(Route route)
            throws SQLException {

        return repository.findRows(route);
    }

    public void create(
            Route route,
            Map<String, String> values
    ) throws SQLException {

        repository.create(route, values);
    }

    public void delete(
            Route route,
            long id
    ) throws SQLException {

        repository.delete(route, id);
    }
    
}
