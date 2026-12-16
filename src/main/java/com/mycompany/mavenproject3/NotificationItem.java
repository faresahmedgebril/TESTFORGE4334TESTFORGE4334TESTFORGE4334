/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

import java.time.LocalDateTime;

public record NotificationItem(
        long id,
        String title,
        String message,
        String type,
        boolean read,
        LocalDateTime createdAt
) {
}