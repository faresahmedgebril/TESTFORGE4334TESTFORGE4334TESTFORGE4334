/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mavenproject3;

public class User {

    private long userId;
    private String fullName;
    private String email;
    private String globalRole;
    private String accountStatus;
    private String avatarUrl;

    public User(
            long userId,
            String fullName,
            String email,
            String globalRole,
            String accountStatus,
            String avatarUrl
    ) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.globalRole = globalRole;
        this.accountStatus = accountStatus;
        this.avatarUrl = avatarUrl;
    }

    public long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getGlobalRole() {
        return globalRole;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }
    public void setFullName(String fullName) {
    this.fullName = fullName;
}

public void setAvatarUrl(String avatarUrl) {
    this.avatarUrl = avatarUrl;
}
}