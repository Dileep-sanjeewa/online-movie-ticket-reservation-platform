package com.moviebooking.model;

/**
 * Customer — Extends User. Represents a registered customer.
 *
 * OOP Concepts Applied:
 * - INHERITANCE : Inherits all fields and methods from User.
 * - ENCAPSULATION : Extra field (membershipType) is private.
 * - POLYMORPHISM : Overrides displayDetails() from User.
 *
 * File format (CSV):
 * userId,name,email,phone,username,password,role,membershipType
 */
public class Customer extends User {

    // Extra field specific to Customer
    private String membershipType; // "Regular" or "Premium"

    // ── Default Constructor ───────────────────────────────────────
    public Customer() {
        super();
        this.membershipType = "Regular";
    }

    // ── Parameterized Constructor (without membership) ────────────
    public Customer(String userId, String name, String email, String phone,
            String username, String password) {
        super(userId, name, email, phone, username, password, "Customer");
        this.membershipType = "Regular";
    }

    // ── Parameterized Constructor (full) ──────────────────────────
    public Customer(String userId, String name, String email, String phone,
            String username, String password, String membershipType) {
        super(userId, name, email, phone, username, password, "Customer");
        this.membershipType = membershipType;
    }

    // ── Polymorphism: overrides abstract method from User ─────────
    @Override
    public String displayDetails() {
        return "[Customer] ID: " + getUserId()
                + " | Name: " + getName()
                + " | Email: " + getEmail()
                + " | Username: " + getUsername()
                + " | Membership: " + membershipType;
    }

    // ── toString() — CSV for file writing ─────────────────────────
    @Override
    public String toString() {
        // Appends membershipType after the base User CSV
        return super.toString() + "," + membershipType;
    }

    // ── fromString() — Rebuild Customer from a CSV line ──────────
    /**
     * Parses a CSV line from users.txt and returns a Customer object.
     * Expected format:
     * userId,name,email,phone,username,password,role,membershipType
     */
    public static Customer fromString(String csvLine) {
        String[] parts = csvLine.trim().split(",", -1);
        if (parts.length < 8)
            return null;

        Customer c = new Customer();
        c.setUserId(parts[0]);
        c.setName(parts[1]);
        c.setEmail(parts[2]);
        c.setPhone(parts[3]);
        c.setUsername(parts[4]);
        c.setPassword(parts[5]);
        c.setRole(parts[6]);
        c.setMembershipType(parts[7]);
        return c;
    }

    // ── Getter / Setter ───────────────────────────────────────────
    public String getMembershipType() {
        return membershipType;
    }

    public void setMembershipType(String membershipType) {
        this.membershipType = membershipType;
    }
}
