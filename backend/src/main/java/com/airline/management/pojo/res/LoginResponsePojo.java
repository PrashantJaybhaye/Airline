package com.airline.management.pojo.res;

/**
 * Outgoing API response POJO for authentication.
 */
public class LoginResponsePojo {

    private String username;
    private boolean authenticated;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public void setAuthenticated(boolean authenticated) {
        this.authenticated = authenticated;
    }
}
