package com.moviebooking.controller;

import com.moviebooking.model.Movie;
import com.moviebooking.model.Showtime;
import com.moviebooking.service.MovieService;
import com.moviebooking.service.ShowtimeService;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * ShowtimeController — Handles all HTTP requests for Showtime Management (Component 03).
 *
 * Routes:
 *   GET  /showtimes                     → List all showtimes (Admin table view)
 *   GET  /showtimes/movie/{movieId}     → Showtimes for a specific movie (customer booking)
 *   GET  /showtimes/add                 → Show add-showtime form  (Admin only)
 *   POST /showtimes/add                 → Save new showtime       (Admin only)
 *   GET  /showtimes/edit/{id}           → Show edit form          (Admin only)
 *   POST /showtimes/update              → Save updated showtime   (Admin only)
 *   GET  /showtimes/delete/{id}         → Delete a showtime       (Admin only)
 */
@Controller
@RequestMapping("/showtimes")
public class ShowtimeController {

    private final ShowtimeService showtimeService = new ShowtimeService();
    private final MovieService    movieService    = new MovieService();

    // ─────────────────────────────────────────────────────────────
    //  GET /showtimes — List all showtimes (Admin table)
    // ─────────────────────────────────────────────────────────────
    @GetMapping
    public String listShowtimes(HttpSession session, Model model) {
        List<Showtime> showtimes = showtimeService.getAllShowtimes();
        List<Movie>    movies    = movieService.getAllMovies();

        model.addAttribute("showtimes",       showtimes);
        model.addAttribute("movies",          movies);
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        model.addAttribute("sessionUserRole", session.getAttribute("sessionUserRole"));
        return "showtime-list";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /showtimes/movie/{movieId} — Showtimes for a movie
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/movie/{movieId}")
    public String showByMovie(@PathVariable("movieId") String movieId,
                              HttpSession session, Model model,
                              RedirectAttributes redirectAttributes) {

        // Require login to book
        if (session.getAttribute("sessionUserId") == null) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Please login to view showtimes and book tickets.");
            return "redirect:/login";
        }

        Movie movie = movieService.searchMovieById(movieId);
        if (movie == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Movie not found: " + movieId);
            return "redirect:/movies";
        }

        List<Showtime> showtimes = showtimeService.getShowtimesByMovieId(movieId);

        model.addAttribute("movie",           movie);
        model.addAttribute("showtimes",       showtimes);
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        model.addAttribute("sessionUserRole", session.getAttribute("sessionUserRole"));
        return "showtime-list";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /showtimes/add — Show the add-showtime form (Admin only)
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/add")
    public String showAddPage(HttpSession session, Model model,
                              RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied. Admin login required.");
            return "redirect:/login";
        }

        model.addAttribute("movies",          movieService.getAllMovies());
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        return "add-showtime";
    }

    // ─────────────────────────────────────────────────────────────
    //  POST /showtimes/add — Save a new showtime
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/add")
    public String addShowtime(@RequestParam String movieId,
                              @RequestParam String hallName,
                              @RequestParam String showDate,
                              @RequestParam String showTime,
                              @RequestParam String ticketPrice,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        // ── Server-side validation ──────────────────────────────
        if (movieId == null || movieId.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a movie.");
            return "redirect:/showtimes/add";
        }
        if (hallName == null || hallName.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Hall name is required.");
            return "redirect:/showtimes/add";
        }
        if (showDate == null || showDate.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Show date is required.");
            return "redirect:/showtimes/add";
        }
        if (showTime == null || showTime.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Show time is required.");
            return "redirect:/showtimes/add";
        }
        double priceVal;
        try {
            priceVal = Double.parseDouble(ticketPrice.trim());
            if (priceVal <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ticket price must be a valid positive number.");
            return "redirect:/showtimes/add";
        }
        // ────────────────────────────────────────────────────────

        String showtimeId = showtimeService.generateShowtimeId();

        Showtime showtime = new Showtime(showtimeId, movieId.trim(), hallName.trim(),
                                        showDate.trim(), showTime.trim(), priceVal);

        boolean success = showtimeService.addShowtime(showtime);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Showtime " + showtimeId + " added successfully for movie " + movieId + ".");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to add showtime. Please try again.");
        }

        return "redirect:/showtimes";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /showtimes/edit/{id} — Show the edit form (Admin only)
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/edit/{id}")
    public String showEditPage(@PathVariable("id") String showtimeId,
                               HttpSession session, Model model,
                               RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        Showtime showtime = showtimeService.searchShowtimeById(showtimeId);
        if (showtime == null) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Showtime not found: " + showtimeId);
            return "redirect:/showtimes";
        }

        model.addAttribute("showtime",        showtime);
        model.addAttribute("movies",          movieService.getAllMovies());
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        return "edit-showtime";
    }

    // ─────────────────────────────────────────────────────────────
    //  POST /showtimes/update — Save updated showtime
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/update")
    public String updateShowtime(@RequestParam String showtimeId,
                                 @RequestParam String movieId,
                                 @RequestParam String hallName,
                                 @RequestParam String showDate,
                                 @RequestParam String showTime,
                                 @RequestParam String ticketPrice,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        // ── Validation ──────────────────────────────────────────
        if (hallName == null || hallName.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Hall name is required.");
            return "redirect:/showtimes/edit/" + showtimeId;
        }
        double priceVal;
        try {
            priceVal = Double.parseDouble(ticketPrice.trim());
            if (priceVal <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ticket price must be a valid positive number.");
            return "redirect:/showtimes/edit/" + showtimeId;
        }
        // ────────────────────────────────────────────────────────

        Showtime updated = new Showtime(showtimeId, movieId.trim(), hallName.trim(),
                                        showDate.trim(), showTime.trim(), priceVal);

        boolean success = showtimeService.updateShowtime(updated);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Showtime " + showtimeId + " updated successfully.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to update showtime. Record not found.");
        }

        return "redirect:/showtimes";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /showtimes/delete/{id} — Delete a showtime (Admin only)
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/delete/{id}")
    public String deleteShowtime(@PathVariable("id") String showtimeId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        boolean success = showtimeService.deleteShowtime(showtimeId);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Showtime " + showtimeId + " deleted successfully.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Showtime not found: " + showtimeId);
        }

        return "redirect:/showtimes";
    }

    // ─────────────────────────────────────────────────────────────
    //  PRIVATE — Admin check
    // ─────────────────────────────────────────────────────────────
    private boolean isAdmin(HttpSession session) {
        Object role = session.getAttribute("sessionUserRole");
        return "Admin".equalsIgnoreCase(role != null ? role.toString() : "");
    }
}
