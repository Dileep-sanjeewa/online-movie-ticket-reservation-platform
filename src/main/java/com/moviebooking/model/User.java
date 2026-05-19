package com.moviebooking.model;

/**
 * User — Abstract base class for all system users.
 *
 * OOP Concepts Applied:
 * - ENCAPSULATION : All fields are private; accessed via public
 * getters/setters.
 * - ABSTRACTION : Abstract class cannot be instantiated directly.
 * - INHERITANCE : Customer and AdminUser extend this class.
 *
 * File format (CSV):
 * userId,name,email,phone,username,password,role
 */
public abstract class User {

    // ── Private fields (Encapsulation) ────────────────────────────
    private String userId;
    private String name;
    private String email;
    private String phone;
    private String username;
    private String password;
    private String role; // "Customer" or "Admin"

    // ── Default Constructor ───────────────────────────────────────
    public User() {
    }

    // ── Parameterized Constructor ─────────────────────────────────
    public User(String userId, String name, String email, String phone,
            String username, String password, String role) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // ── Abstract Methods (Polymorphism) ───────────────────────────
    /**
     * Each subclass provides its own display format.
     */
    public abstract String displayDetails();

    // ── toString() — Converts object to CSV string for file writing ──
    @Override
    public String toString() {
        return userId + "," + name + "," + email + "," + phone + ","
                + username + "," + password + "," + role;
    }

    // ── parseFields() — Parses a CSV line into field values ───────
    /**
     * Returns the raw fields split from a CSV line.
     * Subclasses can call this to build themselves.
     * Index: 0=userId, 1=name, 2=email, 3=phone,
     * 4=username, 5=password, 6=role
     */
    public static String[] parseFields(String csvLine) {
        return csvLine.trim().split(",", -1);
    }

    // ── Getters ───────────────────────────────────────────────────
    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    // ── Setters ───────────────────────────────────────────────────
    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
