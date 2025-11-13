package com.org.knox.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for logging in. No database is used; credentials are
 * validated against application properties for now.
 */
public class LoginRequest {

    @NotBlank
    private String username;

    @NotBlank
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
