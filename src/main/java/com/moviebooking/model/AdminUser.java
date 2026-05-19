package com.moviebooking.model;

/**
 * AdminUser — Extends User. Represents an administrator account.
 *
 * OOP Concepts Applied:
 * - INHERITANCE : Inherits all fields and methods from User.
 * - ENCAPSULATION : Extra field (permissionLevel) is private.
 * - POLYMORPHISM : Overrides displayDetails() from User.
 *
 * File format (CSV):
 * userId,name,email,phone,username,password,role,permissionLevel
 */
public class AdminUser extends User {

    // Extra field specific to AdminUser
    private String permissionLevel; // "Full" or "ReadOnly"

    // ── Default Constructor ───────────────────────────────────────
    public AdminUser() {
        super();
        this.permissionLevel = "Full";
    }

    // ── Parameterized Constructor (without permissionLevel) ───────
    public AdminUser(String userId, String name, String email, String phone,
            String username, String password) {
        super(userId, name, email, phone, username, password, "Admin");
        this.permissionLevel = "Full";
    }

    // ── Parameterized Constructor (full) ──────────────────────────
    public AdminUser(String userId, String name, String email, String phone,
            String username, String password, String permissionLevel) {
        super(userId, name, email, phone, username, password, "Admin");
        this.permissionLevel = permissionLevel;
    }

    // ── Polymorphism: overrides abstract method from User ─────────
    @Override
    public String displayDetails() {
        return "[Admin] ID: " + getUserId()
                + " | Name: " + getName()
                + " | Email: " + getEmail()
                + " | Username: " + getUsername()
                + " | Permission: " + permissionLevel;
    }

    // ── toString() — CSV for file writing ─────────────────────────
    @Override
    public String toString() {
        // Appends permissionLevel after the base User CSV
        return super.toString() + "," + permissionLevel;
    }

    // ── fromString() — Rebuild AdminUser from a CSV line ─────────
    /**
     * Parses a CSV line from users.txt and returns an AdminUser object.
     * Expected format:
     * userId,name,email,phone,username,password,role,permissionLevel
     */
    public static AdminUser fromString(String csvLine) {
        String[] parts = csvLine.trim().split(",", -1);
        if (parts.length < 8)
            return null;

        AdminUser a = new AdminUser();
        a.setUserId(parts[0]);
        a.setName(parts[1]);
        a.setEmail(parts[2]);
        a.setPhone(parts[3]);
        a.setUsername(parts[4]);
        a.setPassword(parts[5]);
        a.setRole(parts[6]);
        a.setPermissionLevel(parts[7]);
        return a;
    }

    // ── Getter / Setter ───────────────────────────────────────────
    public String getPermissionLevel() {
        return permissionLevel;
    }

    public void setPermissionLevel(String permissionLevel) {
        this.permissionLevel = permissionLevel;
    }
}
