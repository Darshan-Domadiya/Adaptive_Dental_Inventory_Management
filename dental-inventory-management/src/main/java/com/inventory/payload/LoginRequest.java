package com.inventory.payload;

public class LoginRequest {
    private String identifier; // username or email
    private String password;

    // Getters & Setters
    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
