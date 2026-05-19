package com.moviebooking.controller;

import com.moviebooking.model.Movie;
import com.moviebooking.service.BookingService;
import com.moviebooking.service.MovieService;
import com.moviebooking.service.ReviewService;
import com.moviebooking.service.ShowtimeService;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.stream.Collectors;

/**
 * HomeController — Serves the home page and admin dashboard.
 *
 * Routes:
 * GET / → Home page (public)
 * GET /home → Alias → /
 * GET /admin/dashboard → Admin dashboard
 * GET /logout → Clears session and redirects to /login
 */
@Controller
public class HomeController {

    private final MovieService movieService = new MovieService();
    private final ShowtimeService showtimeService = new ShowtimeService();
    private final BookingService bookingService = new BookingService();
    private final ReviewService reviewService = new ReviewService();

    // ─────────────────────────────────────────────────────────────
    // GET / — Home page
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/")
    public String home(HttpSession session, Model model) {
        List<Movie> allMovies = movieService.getAllMovies();

        List<Movie> nowShowing = allMovies.stream()
                .filter(m -> "Now Showing".equalsIgnoreCase(m.getStatus()))
                .collect(Collectors.toList());

        List<Movie> upcoming = allMovies.stream()
                .filter(m -> "Upcoming".equalsIgnoreCase(m.getStatus()))
                .collect(Collectors.toList());

        // Dashboard stats
        int totalMovies = allMovies.size();
        int totalShowtimes = showtimeService.getAllShowtimes().size();
        int totalBookings = bookingService.getAllBookings().size();
        int totalReviews = reviewService.getAllReviews().size();

        model.addAttribute("nowShowingMovies", nowShowing);
        model.addAttribute("upcomingMovies", upcoming);
        model.addAttribute("totalMovies", totalMovies);
        model.addAttribute("totalShowtimes", totalShowtimes);
        model.addAttribute("totalBookings", totalBookings);
        model.addAttribute("totalReviews", totalReviews);
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        model.addAttribute("sessionUserRole", session.getAttribute("sessionUserRole"));
        model.addAttribute("sessionUserId", session.getAttribute("sessionUserId"));
        return "home";
    }

    // Alias
    @GetMapping("/home")
    public String homeAlias(HttpSession session, Model model) {
        return home(session, model);
    }

    // ─────────────────────────────────────────────────────────────
    // GET /admin/dashboard — Admin dashboard
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpSession session, Model model,
            org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {

        Object role = session.getAttribute("sessionUserRole");
        if (!"Admin".equalsIgnoreCase(role != null ? role.toString() : "")) {
            ra.addFlashAttribute("errorMessage", "Access denied. Admin login required.");
            return "redirect:/login";
        }

        return home(session, model); // reuse home stats for now
    }

    // ─────────────────────────────────────────────────────────────
    // GET /logout — Clear session and redirect
    // ─────────────────────────────────────────────────────────────
    // @GetMapping("/logout")
    // public String logout(HttpSession session,
    //         org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
    //     session.invalidate();
    //     ra.addFlashAttribute("successMessage", "You have been logged out successfully.");
    //     return "redirect:/login";
    // }
}
