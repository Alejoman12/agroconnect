package com.agroconnect.model;

import java.io.Serializable;
import java.util.Date;

/**
 * Cuenta de usuario registrada en la base de datos.
 * Tipos válidos: "farmer" | "distributor"
 * (el administrador se gestiona por separado en la BD y tiene su propia tabla).
 */
public class Account implements Serializable {
    private static final long serialVersionUID = 1L;

    private int     id;
    private String  username;
    private String  password;   // en producción: hash BCrypt
    private String  type;       // "farmer" | "distributor"
    private Date    createdAt;
    private boolean active;
    private String  location;   // vereda/municipio (solo campesinos)
    private String  phone;

    public Account() {}

    // ── Getters / Setters ─────────────────────────────────────

    public int     getId()               { return id; }
    public void    setId(int v)          { this.id = v; }

    public String  getUsername()         { return username; }
    public void    setUsername(String v) { this.username = v; }

    public String  getPassword()         { return password; }
    public void    setPassword(String v) { this.password = v; }

    public String  getType()             { return type; }
    public void    setType(String v)     { this.type = v; }

    public Date    getCreatedAt()        { return createdAt; }
    public void    setCreatedAt(Date v)  { this.createdAt = v; }

    public boolean isActive()            { return active; }
    public void    setActive(boolean v)  { this.active = v; }

    public String  getLocation()         { return location; }
    public void    setLocation(String v) { this.location = v; }

    public String  getPhone()            { return phone; }
    public void    setPhone(String v)    { this.phone = v; }

    public boolean isFarmer()      { return "farmer".equals(type); }
    public boolean isDistributor() { return "distributor".equals(type); }

    @Override
    public String toString() {
        return "Account{id=" + id + ", username='" + username
             + "', type='" + type + "', active=" + active + "}";
    }
}
