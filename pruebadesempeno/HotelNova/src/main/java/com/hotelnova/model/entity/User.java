package com.hotelnova.model.entity;

import com.hotelnova.model.enums.UserRole;

public class User {

    private int      id;
    private String   username;
    private String   password;
    private String   fullName;
    private UserRole role;
    private boolean  active;

    public User() {}

    public User(int id, String username, String password,
                String fullName, UserRole role, boolean active) {
        this.id       = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role     = role;
        this.active   = active;
    }

    // ── Getters ──────────────────────────────────────────────────
    public int      getId()       { return id; }
    public String   getUsername() { return username; }
    public String   getPassword() { return password; }
    public String   getFullName() { return fullName; }
    public UserRole getRole()     { return role; }
    public boolean  isActive()    { return active; }

    // ── Setters ──────────────────────────────────────────────────
    public void setId(int id)                  { this.id       = id; }
    public void setUsername(String username)   { this.username = username; }
    public void setPassword(String password)   { this.password = password; }
    public void setFullName(String fullName)   { this.fullName = fullName; }
    public void setRole(UserRole role)         { this.role     = role; }
    public void setActive(boolean active)      { this.active   = active; }

    @Override
    public String toString() {
        return String.format("User{id=%d, username='%s', role=%s, active=%b}",
                id, username, role, active);
    }
}
