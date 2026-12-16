/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import java.time.LocalDateTime;

public record ActivityItem(
        String action,
        String entityType,
        String details,
        String userName,
        LocalDateTime createdAt
) {
}