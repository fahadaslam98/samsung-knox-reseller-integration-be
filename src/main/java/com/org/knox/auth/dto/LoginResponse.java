package com.org.knox.auth.dto;

import java.util.List;

/**
 * Response payload for successful login. Returns a JWT along with
 * lightweight user info for the React app to store and display.
 */
public class LoginResponse {
    private String token;
    private String tokenType = "Bearer"; // conventional token type
    private String username;
    private List<String> roles;

    public LoginResponse() {
    }

    public LoginResponse(String token, String username, List<String> roles) {
        this.token = token;
        this.username = username;
        this.roles = roles;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }
}
