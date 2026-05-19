package com.moviebooking.controller;

import com.moviebooking.model.AdminUser;
import com.moviebooking.model.Customer;
import com.moviebooking.model.User;
import com.moviebooking.service.UserService;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * UserController — Handles all HTTP requests for User Management (Component 01).
 *
 * Routes:
 *   GET  /register         → Show registration form
 *   POST /register         → Process registration
 *   GET  /login            → Show login form
 *   POST /login            → Process login
 *   GET  /users            → List all users  (Admin only)
 *   GET  /users/edit/{id}  → Show edit form for a user (Admin only)
 *   POST /users/update     → Save updated user details
 *   GET  /users/delete/{id}→ Delete a user record (Admin only)
 */
@Controller
public class UserController {

    // UserService handles all business logic; no Spring @Autowired needed
    // because we are using plain Java (no database / Spring Data)
    private final UserService userService = new UserService();

    // ─────────────────────────────────────────────────────────────
    //  GET /register — Show the registration form
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";   // resolves to templates/register.html
    }

    // ─────────────────────────────────────────────────────────────
    //  POST /register — Process the submitted registration form
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/register")
    public String processRegister(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam(defaultValue = "Customer") String role,
            RedirectAttributes redirectAttributes) {

        // ── Server-side validation ──────────────────────────────
        if (name == null || name.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Name is required.");
            return "redirect:/register";
        }
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please enter a valid email address (must contain @).");
            return "redirect:/register";
        }
        if (phone == null || phone.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Phone number is required.");
            return "redirect:/register";
        }
        if (username == null || username.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Username is required.");
            return "redirect:/register";
        }
        if (password == null || password.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Password is required.");
            return "redirect:/register";
        }
        if (password.trim().length() < 4) {
            redirectAttributes.addFlashAttribute("errorMessage", "Password must be at least 4 characters.");
            return "redirect:/register";
        }
        // ────────────────────────────────────────────────────────

        // Generate a new unique userId
        String userId = userService.generateUserId();

        // Build the correct subclass based on role
        User newUser;
        if ("Admin".equalsIgnoreCase(role)) {
            newUser = new AdminUser(userId, name.trim(), email.trim(), phone.trim(), username.trim(), password, "Full");
        } else {
            newUser = new Customer(userId, name.trim(), email.trim(), phone.trim(), username.trim(), password, "Regular");
        }

        boolean success = userService.registerUser(newUser);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Registration successful! Welcome to CineBook. Please log in.");
            return "redirect:/login";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Username '" + username.trim() + "' is already taken. Please try a different username.");
            return "redirect:/register";
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /login — Show the login form
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";      // resolves to templates/login.html
    }

    // ─────────────────────────────────────────────────────────────
    //  POST /login — Validate credentials and start session
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/login")
    public String processLogin(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        // ── Validation ──────────────────────────────────────────
        if (username == null || username.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Username is required.");
            return "redirect:/login";
        }
        if (password == null || password.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Password is required.");
            return "redirect:/login";
        }
        // ────────────────────────────────────────────────────────

        User user = userService.login(username.trim(), password);

        if (user != null) {
            // Store user info in session
            session.setAttribute("loggedInUser", user);
            session.setAttribute("sessionUserId",   user.getUserId());
            session.setAttribute("sessionUsername", user.getUsername());
            session.setAttribute("sessionUserName", user.getName());
            session.setAttribute("sessionUserRole", user.getRole());

            redirectAttributes.addFlashAttribute("successMessage",
                    "Welcome back, " + user.getName() + "!");

            // Route to the correct dashboard based on role
            if ("Admin".equalsIgnoreCase(user.getRole())) {
                return "redirect:/admin/dashboard";
            } else {
                return "redirect:/";
            }
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Invalid username or password. Please try again.");
            return "redirect:/login";
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /logout — Invalidate session and redirect to home
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /users — List all users (Admin only)
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/users")
    public String listUsers(HttpSession session, Model model,
                            RedirectAttributes redirectAttributes) {

        // Access control: Admins only
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Access denied. Admin login required.");
            return "redirect:/login";
        }

        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        return "users";      // resolves to templates/users.html
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /users/edit/{id} — Show the edit form for a user
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/users/edit/{id}")
    public String showEditUser(@PathVariable("id") String userId,
                               HttpSession session,
                               Model model,
                               RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        User user = userService.searchUserById(userId);

        if (user == null) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "User not found: " + userId);
            return "redirect:/users";
        }

        model.addAttribute("user", user);
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        return "edit-user";  // resolves to templates/edit-user.html
    }

    // ─────────────────────────────────────────────────────────────
    //  POST /users/update — Save updated user details
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/users/update")
    public String updateUser(
            @RequestParam String userId,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String role,
            @RequestParam(defaultValue = "Regular") String extra,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        // Rebuild the correct subclass with updated values
        User updatedUser;
        if ("Admin".equalsIgnoreCase(role)) {
            updatedUser = new AdminUser(userId, name, email, phone, username, password, extra);
        } else {
            updatedUser = new Customer(userId, name, email, phone, username, password, extra);
        }

        boolean success = userService.updateUser(updatedUser);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "User '" + username + "' updated successfully.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to update user. Record not found.");
        }

        return "redirect:/users";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /users/delete/{id} — Delete a user record (Admin only)
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable("id") String userId,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        boolean success = userService.deleteUser(userId);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "User deleted successfully.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "User not found: " + userId);
        }

        return "redirect:/users";
    }

    // ─────────────────────────────────────────────────────────────
    //  PRIVATE HELPER — Check if the session belongs to an Admin
    // ─────────────────────────────────────────────────────────────
    private boolean isAdmin(HttpSession session) {
        Object role = session.getAttribute("sessionUserRole");
        return "Admin".equalsIgnoreCase(role != null ? role.toString() : "");
    }
}
