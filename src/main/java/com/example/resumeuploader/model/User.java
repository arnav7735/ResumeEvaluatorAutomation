package com.example.resumeuploader.model;

/**
 * Represents a user in the system.
 * This is a simple Plain Old Java Object (POJO) to hold user data.
 */
public class User {

    private String email;
    private String password;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
