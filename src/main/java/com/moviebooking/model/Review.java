package com.moviebooking.model;

/**
 * Review — Represents a customer review and rating for a movie.
 *
 * OOP Concepts Applied:
 * - ENCAPSULATION : All fields are private; accessed via public getters/setters.
 *
 * File format (CSV):
 *   reviewId,userId,movieId,rating,comment
 */
public class Review {

    // ── Private fields (Encapsulation) ────────────────────────────
    private String reviewId;
    private String userId;
    private String movieId;
    private int    rating;    // 1 to 5 stars
    private String comment;

    // ── Default Constructor ───────────────────────────────────────
    public Review() {}

    // ── Parameterized Constructor ─────────────────────────────────
    public Review(String reviewId, String userId, String movieId,
                  int rating, String comment) {
        this.reviewId = reviewId;
        this.userId   = userId;
        this.movieId  = movieId;
        this.rating   = rating;
        this.comment  = comment;
    }

    // ── Business Logic Methods ────────────────────────────────────
    /** Returns a star string representation of the rating (e.g. "★★★★☆"). */
    public String getStarRating() {
        StringBuilder stars = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            stars.append(i <= rating ? "★" : "☆");
        }
        return stars.toString();
    }

    /** Updates this review's rating and comment. */
    public void updateReview(int newRating, String newComment) {
        this.rating  = newRating;
        this.comment = newComment;
    }

    // ── toString() — CSV for file writing ─────────────────────────
    @Override
    public String toString() {
        return reviewId + "," + userId + "," + movieId + ","
                + rating + "," + comment;
    }

    // ── fromString() — Rebuild Review from a CSV line ─────────────
    /**
     * Parses a CSV line from reviews.txt and returns a Review object.
     * Expected format:
     *   reviewId,userId,movieId,rating,comment
     *
     * Note: split limit of 5 ensures the comment field (index 4)
     * captures any commas that may appear within the comment text.
     */
    public static Review fromString(String csvLine) {
        String[] parts = csvLine.trim().split(",", 5);
        if (parts.length < 5) return null;

        Review r = new Review();
        r.setReviewId(parts[0]);
        r.setUserId(parts[1]);
        r.setMovieId(parts[2]);
        try { r.setRating(Integer.parseInt(parts[3].trim())); }
        catch (NumberFormatException e) { r.setRating(0); }
        r.setComment(parts[4]);
        return r;
    }

    // ── Getters ───────────────────────────────────────────────────
    public String getReviewId() { return reviewId; }
    public String getUserId()   { return userId; }
    public String getMovieId()  { return movieId; }
    public int    getRating()   { return rating; }
    public String getComment()  { return comment; }

    // ── Setters ───────────────────────────────────────────────────
    public void setReviewId(String reviewId) { this.reviewId = reviewId; }
    public void setUserId(String userId)     { this.userId   = userId; }
    public void setMovieId(String movieId)   { this.movieId  = movieId; }
    public void setRating(int rating)        { this.rating   = rating; }
    public void setComment(String comment)   { this.comment  = comment; }
}
