package com.moviebooking.service;

import com.moviebooking.model.AdminUser;
import com.moviebooking.model.Customer;
import com.moviebooking.model.User;
import com.moviebooking.util.FileHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * UserService — Business logic layer for User Management (Component 01).
 *
 * Responsibilities:
 * - Register new users (Customer or Admin)
 * - Retrieve all users or search by ID / username
 * - Update and delete user records
 * - Authenticate login credentials
 *
 * Data file: data/users.txt
 * CSV format: userId,name,email,phone,username,password,role,extra
 *   where "extra" = membershipType  (Customer)
 *              or = permissionLevel (Admin)
 *
 * Uses FileHandler for all file read/write operations.
 */
public class UserService {

    // ── CSV field indices ─────────────────────────────────────────
    private static final int IDX_USER_ID   = 0;
    private static final int IDX_NAME      = 1;
    private static final int IDX_EMAIL     = 2;
    private static final int IDX_PHONE     = 3;
    private static final int IDX_USERNAME  = 4;
    private static final int IDX_PASSWORD  = 5;
    private static final int IDX_ROLE      = 6;
    private static final int IDX_EXTRA     = 7;

    // ─────────────────────────────────────────────────────────────
    //  CREATE — Register a new user
    // ─────────────────────────────────────────────────────────────

    /**
     * Registers a new user by appending their record to users.txt.
     *
     * Validation:
     * - userId and username must not already exist in the file.
     *
     * @param user  A Customer or AdminUser object with all fields set.
     * @return      true  if registration succeeded,
     *              false if userId or username already exists.
     */
    public boolean registerUser(User user) {
        // Guard: reject duplicate userId
        if (searchUserById(user.getUserId()) != null) {
            System.err.println("[UserService] REGISTER FAILED: userId '"
                    + user.getUserId() + "' already exists.");
            return false;
        }

        // Guard: reject duplicate username
        if (searchUserByUsername(user.getUsername()) != null) {
            System.err.println("[UserService] REGISTER FAILED: username '"
                    + user.getUsername() + "' already taken.");
            return false;
        }

        // Persist the record using the model's own toString() (CSV)
        FileHandler.appendLine(FileHandler.USERS_FILE, user.toString());
        System.out.println("[UserService] Registered: " + user.displayDetails());
        return true;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Get all users
    // ─────────────────────────────────────────────────────────────

    /**
     * Reads every record from users.txt and returns them as a list of User objects.
     * Each line is parsed into Customer or AdminUser based on the role field.
     *
     * @return  List of User objects (may be empty if file has no records).
     */
    public List<User> getAllUsers() {
        List<String> lines = FileHandler.readAllLines(FileHandler.USERS_FILE);
        List<User> users = new ArrayList<>();

        for (String line : lines) {
            User user = parseLine(line);
            if (user != null) {
                users.add(user);
            }
        }

        return users;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Search by userId
    // ─────────────────────────────────────────────────────────────

    /**
     * Searches users.txt for a record whose userId (field 0) matches.
     *
     * @param userId  The userId to search for (e.g. "U001").
     * @return        The matching User object, or null if not found.
     */
    public User searchUserById(String userId) {
        List<String> lines = FileHandler.readAllLines(FileHandler.USERS_FILE);

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_USER_ID
                    && parts[IDX_USER_ID].trim().equalsIgnoreCase(userId.trim())) {
                return parseLine(line);
            }
        }

        return null; // not found
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Search by username
    // ─────────────────────────────────────────────────────────────

    /**
     * Searches users.txt for a record whose username (field 4) matches.
     *
     * @param username  The username to search for (e.g. "kasun").
     * @return          The matching User object, or null if not found.
     */
    public User searchUserByUsername(String username) {
        List<String> lines = FileHandler.readAllLines(FileHandler.USERS_FILE);

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_USERNAME
                    && parts[IDX_USERNAME].trim().equalsIgnoreCase(username.trim())) {
                return parseLine(line);
            }
        }

        return null; // not found
    }

    // ─────────────────────────────────────────────────────────────
    //  UPDATE — Update an existing user record
    // ─────────────────────────────────────────────────────────────

    /**
     * Replaces the existing record for user.getUserId() with the
     * updated CSV produced by user.toString().
     *
     * @param user  The updated User object (userId must already exist).
     * @return      true if the record was found and updated, false otherwise.
     */
    public boolean updateUser(User user) {
        boolean updated = FileHandler.updateLine(
                FileHandler.USERS_FILE,
                user.getUserId(),
                user.toString()
        );

        if (updated) {
            System.out.println("[UserService] Updated: " + user.displayDetails());
        }

        return updated;
    }

    // ─────────────────────────────────────────────────────────────
    //  DELETE — Remove a user record
    // ─────────────────────────────────────────────────────────────

    /**
     * Permanently removes the record with the given userId from users.txt.
     *
     * @param userId  The userId of the record to remove (e.g. "U003").
     * @return        true if the record was found and deleted, false otherwise.
     */
    public boolean deleteUser(String userId) {
        boolean deleted = FileHandler.deleteLine(FileHandler.USERS_FILE, userId);

        if (deleted) {
            System.out.println("[UserService] Deleted user: " + userId);
        }

        return deleted;
    }

    // ─────────────────────────────────────────────────────────────
    //  AUTH — Validate login credentials
    // ─────────────────────────────────────────────────────────────

    /**
     * Attempts to log in a user by matching username and password.
     *
     * @param username  The username entered on the login form.
     * @param password  The password entered on the login form.
     * @return          The authenticated User object if credentials match,
     *                  or null if login fails.
     */
    public User login(String username, String password) {
        User user = searchUserByUsername(username);

        if (user != null && user.getPassword().equals(password)) {
            System.out.println("[UserService] Login successful: " + user.displayDetails());
            return user;
        }

        System.err.println("[UserService] Login FAILED for username: " + username);
        return null;
    }

    // ─────────────────────────────────────────────────────────────
    //  HELPER — Generate the next available userId
    // ─────────────────────────────────────────────────────────────

    /**
     * Scans existing records to find the highest userId number,
     * then returns the next ID in the sequence.
     *
     * Example: if "U003" is the highest, returns "U004".
     *
     * @return  A new unique userId string (e.g. "U005").
     */
    public String generateUserId() {
        List<String> lines = FileHandler.readAllLines(FileHandler.USERS_FILE);
        int maxNumber = 0;

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_USER_ID) {
                String id = parts[IDX_USER_ID].trim();
                if (id.startsWith("U")) {
                    try {
                        int num = Integer.parseInt(id.substring(1));
                        if (num > maxNumber) {
                            maxNumber = num;
                        }
                    } catch (NumberFormatException ignored) {}
                }
            }
        }

        // Format as U001, U002, ... U010, U011, etc.
        return String.format("U%03d", maxNumber + 1);
    }

    // ─────────────────────────────────────────────────────────────
    //  PRIVATE — Parse a CSV line into a User subclass object
    // ─────────────────────────────────────────────────────────────

    /**
     * Reads the role field (index 6) to decide which subclass to build.
     * Returns null if the line is malformed or role is unrecognised.
     *
     * @param line  A CSV line from users.txt
     * @return      A Customer or AdminUser object, or null on error.
     */
    private User parseLine(String line) {
        if (line == null || line.isBlank()) return null;

        String[] parts = line.split(",", -1);
        if (parts.length < 7) return null;

        String role = parts[IDX_ROLE].trim();

        if ("Admin".equalsIgnoreCase(role)) {
            // Build AdminUser
            AdminUser admin = new AdminUser();
            admin.setUserId(parts[IDX_USER_ID].trim());
            admin.setName(parts[IDX_NAME].trim());
            admin.setEmail(parts[IDX_EMAIL].trim());
            admin.setPhone(parts[IDX_PHONE].trim());
            admin.setUsername(parts[IDX_USERNAME].trim());
            admin.setPassword(parts[IDX_PASSWORD].trim());
            admin.setRole(role);
            admin.setPermissionLevel(parts.length > IDX_EXTRA
                    ? parts[IDX_EXTRA].trim() : "Full");
            return admin;

        } else {
            // Build Customer (default for any role other than Admin)
            Customer customer = new Customer();
            customer.setUserId(parts[IDX_USER_ID].trim());
            customer.setName(parts[IDX_NAME].trim());
            customer.setEmail(parts[IDX_EMAIL].trim());
            customer.setPhone(parts[IDX_PHONE].trim());
            customer.setUsername(parts[IDX_USERNAME].trim());
            customer.setPassword(parts[IDX_PASSWORD].trim());
            customer.setRole("Customer");
            customer.setMembershipType(parts.length > IDX_EXTRA
                    ? parts[IDX_EXTRA].trim() : "Regular");
            return customer;
        }
    }
}
