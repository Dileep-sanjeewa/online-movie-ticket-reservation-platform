package com.moviebooking.controller;

import com.moviebooking.model.Movie;
import com.moviebooking.model.Review;
import com.moviebooking.service.MovieService;
import com.moviebooking.service.ReviewService;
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
 * ReviewController — Handles all HTTP requests for Review Management (Component 06).
 *
 * Routes:
 *   GET  /reviews                   → Admin: list all reviews
 *   GET  /reviews/add               → Show add-review form
 *   POST /reviews/add               → Save new review
 *   GET  /reviews/movie/{movieId}   → All reviews for a specific movie
 *   GET  /reviews/edit/{id}         → Show edit form (Admin or review owner)
 *   POST /reviews/update            → Save updated review
 *   GET  /reviews/delete/{id}       → Delete a review
 */
@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService = new ReviewService();
    private final MovieService  movieService  = new MovieService();

    // ─────────────────────────────────────────────────────────────
    //  GET /reviews — Admin: list all reviews
    // ─────────────────────────────────────────────────────────────
    @GetMapping
    public String listAllReviews(HttpSession session, Model model,
                                 RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied. Admin login required.");
            return "redirect:/login";
        }

        model.addAttribute("reviews",       reviewService.getAllReviews());
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        model.addAttribute("sessionUserRole", session.getAttribute("sessionUserRole"));
        return "review-list";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /reviews/movie/{movieId} — Reviews for a specific movie
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/movie/{movieId}")
    public String reviewsByMovie(@PathVariable("movieId") String movieId,
                                 HttpSession session, Model model,
                                 RedirectAttributes redirectAttributes) {

        Movie movie = movieService.searchMovieById(movieId);
        if (movie == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Movie not found: " + movieId);
            return "redirect:/movies";
        }

        List<Review> reviews   = reviewService.getReviewsByMovieId(movieId);
        double       avgRating = reviewService.getAverageRating(movieId);

        model.addAttribute("movie",           movie);
        model.addAttribute("reviews",         reviews);
        model.addAttribute("avgRating",       avgRating);
        model.addAttribute("reviewCount",     reviews.size());
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        model.addAttribute("sessionUserRole", session.getAttribute("sessionUserRole"));
        model.addAttribute("sessionUserId",   session.getAttribute("sessionUserId"));
        return "movie-reviews";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /reviews/add — Show the add-review form
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/add")
    public String showAddReviewForm(@RequestParam(required = false) String movieId,
                                    HttpSession session, Model model,
                                    RedirectAttributes redirectAttributes) {

        if (session.getAttribute("sessionUserId") == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please login to write a review.");
            return "redirect:/login";
        }

        model.addAttribute("movies",          movieService.getAllMovies());
        model.addAttribute("preselectedMovie", movieId);
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        return "add-review";
    }

    // ─────────────────────────────────────────────────────────────
    //  POST /reviews/add — Save a new review
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/add")
    public String addReview(@RequestParam String movieId,
                            @RequestParam String rating,
                            @RequestParam String comment,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {

        String userId = (String) session.getAttribute("sessionUserId");

        if (userId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Session expired. Please login again.");
            return "redirect:/login";
        }

        // ── Server-side validation ──────────────────────────────
        if (movieId == null || movieId.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a movie to review.");
            return "redirect:/reviews/add";
        }
        int ratingVal;
        try {
            ratingVal = Integer.parseInt(rating.trim());
        } catch (NumberFormatException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a rating (1-5 stars).");
            return "redirect:/reviews/add?movieId=" + movieId;
        }
        if (ratingVal < 1 || ratingVal > 5) {
            redirectAttributes.addFlashAttribute("errorMessage", "Rating must be between 1 and 5.");
            return "redirect:/reviews/add?movieId=" + movieId;
        }
        if (comment == null || comment.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please write a review comment.");
            return "redirect:/reviews/add?movieId=" + movieId;
        }
        if (comment.trim().length() < 10) {
            redirectAttributes.addFlashAttribute("errorMessage", "Review must be at least 10 characters long.");
            return "redirect:/reviews/add?movieId=" + movieId;
        }
        // ────────────────────────────────────────────────────────

        String reviewId = reviewService.generateReviewId();

        Review review = new Review();
        review.setReviewId(reviewId);
        review.setUserId(userId);
        review.setMovieId(movieId.trim());
        review.setRating(ratingVal);
        review.setComment(comment.trim());

        boolean success = reviewService.addReview(review);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Your review was submitted successfully! Thank you for your feedback.");
            return "redirect:/reviews/movie/" + movieId;
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to submit review. Please try again.");
            return "redirect:/reviews/add?movieId=" + movieId;
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /reviews/edit/{id} — Show the edit form
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/edit/{id}")
    public String showEditReviewForm(@PathVariable("id") String reviewId,
                                     HttpSession session, Model model,
                                     RedirectAttributes redirectAttributes) {

        String userId = (String) session.getAttribute("sessionUserId");
        if (userId == null) {
            return "redirect:/login";
        }

        Review review = reviewService.searchReviewById(reviewId);
        if (review == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Review not found: " + reviewId);
            return "redirect:/reviews";
        }

        // Only Admin or the review's author can edit
        if (!isAdmin(session) && !review.getUserId().equals(userId)) {
            redirectAttributes.addFlashAttribute("errorMessage", "You can only edit your own reviews.");
            return "redirect:/reviews/movie/" + review.getMovieId();
        }

        model.addAttribute("review",          review);
        model.addAttribute("movies",          movieService.getAllMovies());
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        model.addAttribute("sessionUserRole", session.getAttribute("sessionUserRole"));
        return "edit-review";
    }

    // ─────────────────────────────────────────────────────────────
    //  POST /reviews/update — Save updated review
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/update")
    public String updateReview(@RequestParam String reviewId,
                               @RequestParam String userId,
                               @RequestParam String movieId,
                               @RequestParam int    rating,
                               @RequestParam String comment,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {

        String sessionUserId = (String) session.getAttribute("sessionUserId");
        if (sessionUserId == null) {
            return "redirect:/login";
        }

        Review updated = new Review();
        updated.setReviewId(reviewId);
        updated.setUserId(userId);
        updated.setMovieId(movieId);
        updated.setRating(Math.min(5, Math.max(1, rating)));
        updated.setComment(comment.trim());

        boolean success = reviewService.updateReview(updated);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage", "Review updated successfully.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update review.");
        }

        return isAdmin(session) ? "redirect:/reviews" : "redirect:/reviews/movie/" + movieId;
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /reviews/delete/{id} — Delete a review
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/delete/{id}")
    public String deleteReview(@PathVariable("id") String reviewId,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {

        String userId = (String) session.getAttribute("sessionUserId");
        if (userId == null) {
            return "redirect:/login";
        }

        Review review = reviewService.searchReviewById(reviewId);
        boolean isOwner = review != null && review.getUserId().equals(userId);

        if (!isAdmin(session) && !isOwner) {
            redirectAttributes.addFlashAttribute("errorMessage", "You can only delete your own reviews.");
            return review != null ? "redirect:/reviews/movie/" + review.getMovieId() : "redirect:/movies";
        }

        String movieId = review != null ? review.getMovieId() : null;
        boolean success = reviewService.deleteReview(reviewId);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage", "Review deleted.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Review not found.");
        }

        if (isAdmin(session)) return "redirect:/reviews";
        return movieId != null ? "redirect:/reviews/movie/" + movieId : "redirect:/movies";
    }

    // ─────────────────────────────────────────────────────────────
    //  PRIVATE — Admin check
    // ─────────────────────────────────────────────────────────────
    private boolean isAdmin(HttpSession session) {
        Object role = session.getAttribute("sessionUserRole");
        return "Admin".equalsIgnoreCase(role != null ? role.toString() : "");
    }
}
