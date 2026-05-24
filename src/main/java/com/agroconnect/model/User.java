package com.agroconnect.model;

import java.io.Serializable;

/**
 * Representa al usuario autenticado en la sesión HTTP.
 * Roles válidos: "admin", "farmer", "distributor".
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String ROLE_ADMIN       = "admin";
    public static final String ROLE_FARMER      = "farmer";
    public static final String ROLE_DISTRIBUTOR = "distributor";

    private String username;
    private String type;

    public User() {}

    public User(String username, String type) {
        this.username = username;
        this.type     = type;
    }

    public String getUsername()        { return username; }
    public void   setUsername(String v){ this.username = v; }

    public String getType()            { return type; }
    public void   setType(String v)    { this.type = v; }

    public boolean isAdmin()       { return ROLE_ADMIN.equals(type); }
    public boolean isFarmer()      { return ROLE_FARMER.equals(type); }
    public boolean isDistributor() { return ROLE_DISTRIBUTOR.equals(type); }

    @Override
    public String toString() {
        return "User{username='" + username + "', type='" + type + "'}";
    }
}
