package com.moviebooking.controller;

import com.moviebooking.model.Movie;
import com.moviebooking.model.NowShowingMovie;
import com.moviebooking.model.UpcomingMovie;
import com.moviebooking.service.MovieService;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * MovieController — Handles all HTTP requests for Movie Management (Component 02).
 *
 * Routes:
 *   GET  /movies                → List all movies (Now Showing + Upcoming)
 *   GET  /movies/search         → Search movies by title keyword
 *   GET  /movies/add            → Show add-movie form  (Admin only)
 *   POST /movies/add            → Save new movie       (Admin only)
 *   GET  /movies/edit/{id}      → Show edit form       (Admin only)
 *   POST /movies/update         → Save updated movie   (Admin only)
 *   GET  /movies/delete/{id}    → Delete a movie       (Admin only)
 *   GET  /movies/{id}           → Movie details page   (all users)
 */
@Controller
@RequestMapping("/movies")
public class MovieController {

    private final MovieService movieService = new MovieService();

    // ─────────────────────────────────────────────────────────────
    //  GET /movies — Show all movies grouped by status
    // ─────────────────────────────────────────────────────────────
    @GetMapping
    public String listMovies(HttpSession session, Model model) {
        model.addAttribute("nowShowing",   movieService.getNowShowingMovies());
        model.addAttribute("upcoming",     movieService.getUpcomingMovies());
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        model.addAttribute("sessionUserRole", session.getAttribute("sessionUserRole"));
        return "movie-list";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /movies/search — Search movies by title keyword
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/search")
    public String searchMovies(@RequestParam(required = false, defaultValue = "") String keyword,
                               HttpSession session, Model model) {
        if (keyword.isBlank()) {
            return "redirect:/movies";
        }
        model.addAttribute("searchResults",   movieService.searchMovieByTitle(keyword));
        model.addAttribute("keyword",          keyword);
        model.addAttribute("sessionUserName",  session.getAttribute("sessionUserName"));
        model.addAttribute("sessionUserRole",  session.getAttribute("sessionUserRole"));
        return "movie-list";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /movies/add — Show the add-movie form (Admin only)
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/add")
    public String showAddMoviePage(HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied. Admin login required.");
            return "redirect:/login";
        }
        return "add-movie";
    }

    // ─────────────────────────────────────────────────────────────
    //  POST /movies/add — Save a new movie to movies.txt
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/add")
    public String addMovie(@RequestParam String title,
                           @RequestParam String genre,
                           @RequestParam String language,
                           @RequestParam String duration,
                           @RequestParam String description,
                           @RequestParam String status,
                           @RequestParam(defaultValue = "") String extraDate,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        // ── Server-side validation ──────────────────────────────
        if (title == null || title.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Movie title is required.");
            return "redirect:/movies/add";
        }
        if (genre == null || genre.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Genre is required.");
            return "redirect:/movies/add";
        }
        if (language == null || language.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Language is required.");
            return "redirect:/movies/add";
        }
        if (description == null || description.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Description is required.");
            return "redirect:/movies/add";
        }
        int durationInt;
        try {
            durationInt = Integer.parseInt(duration.trim());
            if (durationInt <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Duration must be a valid positive number (in minutes).");
            return "redirect:/movies/add";
        }
        // ────────────────────────────────────────────────────────

        String movieId = movieService.generateMovieId();

        // Build the correct subclass based on status
        Movie movie;
        if ("Now Showing".equalsIgnoreCase(status)) {
            movie = new NowShowingMovie(movieId, title.trim(), genre.trim(), language.trim(),
                                        durationInt, description.trim(), extraDate);
        } else {
            movie = new UpcomingMovie(movieId, title.trim(), genre.trim(), language.trim(),
                                      durationInt, description.trim(), extraDate);
        }

        boolean success = movieService.addMovie(movie);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Movie \"" + title.trim() + "\" added successfully (ID: " + movieId + ").");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to add movie. Please try again.");
        }

        return "redirect:/movies";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /movies/{id} — Movie details page (all logged-in users)
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/{id}")
    public String movieDetails(@PathVariable("id") String movieId,
                               HttpSession session, Model model,
                               RedirectAttributes redirectAttributes) {

        Movie movie = movieService.searchMovieById(movieId);

        if (movie == null) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Movie not found: " + movieId);
            return "redirect:/movies";
        }

        model.addAttribute("movie",            movie);
        model.addAttribute("sessionUserName",  session.getAttribute("sessionUserName"));
        model.addAttribute("sessionUserRole",  session.getAttribute("sessionUserRole"));
        return "movie-details";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /movies/edit/{id} — Show the edit form (Admin only)
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/edit/{id}")
    public String showEditMoviePage(@PathVariable("id") String movieId,
                                    HttpSession session, Model model,
                                    RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        Movie movie = movieService.searchMovieById(movieId);

        if (movie == null) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Movie not found: " + movieId);
            return "redirect:/movies";
        }

        model.addAttribute("movie",           movie);
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        return "edit-movie";
    }

    // ─────────────────────────────────────────────────────────────
    //  POST /movies/update — Save updated movie record
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/update")
    public String updateMovie(@RequestParam String movieId,
                              @RequestParam String title,
                              @RequestParam String genre,
                              @RequestParam String language,
                              @RequestParam String duration,
                              @RequestParam String description,
                              @RequestParam String status,
                              @RequestParam(defaultValue = "") String extraDate,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        // ── Validation ──────────────────────────────────────────
        if (title == null || title.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Movie title is required.");
            return "redirect:/movies/edit/" + movieId;
        }
        int durationInt;
        try {
            durationInt = Integer.parseInt(duration.trim());
            if (durationInt <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Duration must be a valid positive number.");
            return "redirect:/movies/edit/" + movieId;
        }
        // ────────────────────────────────────────────────────────

        // Rebuild the correct subclass with updated values
        Movie updated;
        if ("Now Showing".equalsIgnoreCase(status)) {
            updated = new NowShowingMovie(movieId, title.trim(), genre.trim(), language.trim(),
                                          durationInt, description.trim(), extraDate);
        } else {
            updated = new UpcomingMovie(movieId, title.trim(), genre.trim(), language.trim(),
                                        durationInt, description.trim(), extraDate);
        }

        boolean success = movieService.updateMovie(updated);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Movie \"" + title + "\" updated successfully.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to update movie. Record not found.");
        }

        return "redirect:/movies";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /movies/delete/{id} — Delete a movie (Admin only)
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/delete/{id}")
    public String deleteMovie(@PathVariable("id") String movieId,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        boolean success = movieService.deleteMovie(movieId);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Movie deleted successfully.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Movie not found: " + movieId);
        }

        return "redirect:/movies";
    }

    // ─────────────────────────────────────────────────────────────
    //  PRIVATE — Check if the session belongs to an Admin
    // ─────────────────────────────────────────────────────────────
    private boolean isAdmin(HttpSession session) {
        Object role = session.getAttribute("sessionUserRole");
        return "Admin".equalsIgnoreCase(role != null ? role.toString() : "");
    }
}
