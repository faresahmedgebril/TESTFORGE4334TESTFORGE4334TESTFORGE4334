/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;


import java.sql.SQLException;
import java.util.List;

public interface NotificationRepository {

    List<NotificationItem> findRecent(long userId)
            throws SQLException;

    long countUnread(long userId)
            throws SQLException;

    void markRead(long notificationId, long userId)
            throws SQLException;
}
