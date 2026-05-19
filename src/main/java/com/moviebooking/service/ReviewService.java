package com.moviebooking.service;

import com.moviebooking.model.Review;
import com.moviebooking.util.FileHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * ReviewService — Business logic layer for Review/Feedback Management (Component 06).
 *
 * Responsibilities:
 * - Add, read, update and delete reviews
 * - Retrieve reviews filtered by movieId
 * - Calculate average rating for a movie
 *
 * Data file : data/reviews.txt
 * CSV format: reviewId,userId,movieId,rating,comment
 *
 * Uses FileHandler for all file read/write operations.
 */
public class ReviewService {

    // ── CSV field indices ─────────────────────────────────────────
    private static final int IDX_REVIEW_ID = 0;
    private static final int IDX_USER_ID   = 1;
    private static final int IDX_MOVIE_ID  = 2;
    private static final int IDX_RATING    = 3;
    private static final int IDX_COMMENT   = 4;

    // ─────────────────────────────────────────────────────────────
    //  CREATE — Add a new review
    // ─────────────────────────────────────────────────────────────

    /**
     * Adds a new review by appending it to reviews.txt.
     *
     * Validation:
     * - reviewId must not already exist.
     *
     * @param review  A Review object with all fields set.
     * @return        true if saved successfully, false on duplicate reviewId.
     */
    public boolean addReview(Review review) {
        if (searchReviewById(review.getReviewId()) != null) {
            System.err.println("[ReviewService] ADD FAILED: reviewId '"
                    + review.getReviewId() + "' already exists.");
            return false;
        }

        FileHandler.appendLine(FileHandler.REVIEWS_FILE, buildCsvLine(review));
        System.out.println("[ReviewService] Added review: " + review.getReviewId()
                + " | Movie: " + review.getMovieId()
                + " | Rating: " + review.getRating() + "/5");
        return true;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Get all reviews
    // ─────────────────────────────────────────────────────────────

    /**
     * Reads every record from reviews.txt and returns them as List<Review>.
     *
     * @return  List of Review objects (may be empty if file has no records).
     */
    public List<Review> getAllReviews() {
        List<String> lines = FileHandler.readAllLines(FileHandler.REVIEWS_FILE);
        List<Review> reviews = new ArrayList<>();

        for (String line : lines) {
            Review r = parseLine(line);
            if (r != null) {
                reviews.add(r);
            }
        }

        return reviews;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Get all reviews for a specific movie
    // ─────────────────────────────────────────────────────────────

    /**
     * Returns all reviews whose movieId (field 2) matches.
     *
     * @param movieId  The movie ID to filter by (e.g. "M001").
     * @return         List of Review objects for that movie.
     */
    public List<Review> getReviewsByMovieId(String movieId) {
        List<String> lines = FileHandler.readAllLines(FileHandler.REVIEWS_FILE);
        List<Review> results = new ArrayList<>();

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_MOVIE_ID
                    && parts[IDX_MOVIE_ID].trim().equalsIgnoreCase(movieId.trim())) {
                Review r = parseLine(line);
                if (r != null) {
                    results.add(r);
                }
            }
        }

        return results;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Search by reviewId
    // ─────────────────────────────────────────────────────────────

    /**
     * Searches reviews.txt for a record whose reviewId (field 0) matches.
     *
     * @param reviewId  The ID to search for (e.g. "R001").
     * @return          The matching Review object, or null if not found.
     */
    public Review searchReviewById(String reviewId) {
        List<String> lines = FileHandler.readAllLines(FileHandler.REVIEWS_FILE);

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_REVIEW_ID
                    && parts[IDX_REVIEW_ID].trim().equalsIgnoreCase(reviewId.trim())) {
                return parseLine(line);
            }
        }

        return null;
    }

    // ─────────────────────────────────────────────────────────────
    //  UPDATE — Update an existing review
    // ─────────────────────────────────────────────────────────────

    /**
     * Replaces the existing record for review.getReviewId() with the
     * updated CSV produced by buildCsvLine(review).
     *
     * @param review  The updated Review object.
     * @return        true if found and updated, false otherwise.
     */
    public boolean updateReview(Review review) {
        boolean updated = FileHandler.updateLine(
                FileHandler.REVIEWS_FILE,
                review.getReviewId(),
                buildCsvLine(review)
        );

        if (updated) {
            System.out.println("[ReviewService] Updated review: " + review.getReviewId());
        }

        return updated;
    }

    // ─────────────────────────────────────────────────────────────
    //  DELETE — Remove a review
    // ─────────────────────────────────────────────────────────────

    /**
     * Permanently removes the record with the given reviewId.
     *
     * @param reviewId  The ID of the record to remove.
     * @return          true if found and deleted, false otherwise.
     */
    public boolean deleteReview(String reviewId) {
        boolean deleted = FileHandler.deleteLine(FileHandler.REVIEWS_FILE, reviewId);

        if (deleted) {
            System.out.println("[ReviewService] Deleted review: " + reviewId);
        }

        return deleted;
    }

    // ─────────────────────────────────────────────────────────────
    //  HELPER — Calculate average rating for a movie
    // ─────────────────────────────────────────────────────────────

    /**
     * Calculates the average star rating from all reviews for a movie.
     *
     * @param movieId  The movie to calculate for.
     * @return         Average rating (0.0 if no reviews).
     */
    public double getAverageRating(String movieId) {
        List<Review> reviews = getReviewsByMovieId(movieId);
        if (reviews.isEmpty()) return 0.0;

        double sum = 0;
        for (Review r : reviews) {
            sum += r.getRating();
        }

        return Math.round((sum / reviews.size()) * 10.0) / 10.0;
    }

    // ─────────────────────────────────────────────────────────────
    //  HELPER — Generate the next available reviewId
    // ─────────────────────────────────────────────────────────────

    /**
     * Scans existing records to find the highest reviewId number,
     * then returns the next ID (e.g. "R007" if "R006" is current max).
     *
     * @return  A new unique reviewId string.
     */
    public String generateReviewId() {
        List<String> lines = FileHandler.readAllLines(FileHandler.REVIEWS_FILE);
        int maxNumber = 0;

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_REVIEW_ID) {
                String id = parts[IDX_REVIEW_ID].trim();
                if (id.startsWith("R")) {
                    try {
                        int num = Integer.parseInt(id.substring(1));
                        if (num > maxNumber) maxNumber = num;
                    } catch (NumberFormatException ignored) {}
                }
            }
        }

        return String.format("R%03d", maxNumber + 1);
    }

    // ─────────────────────────────────────────────────────────────
    //  PRIVATE — Build CSV line (handles commas in comments)
    // ─────────────────────────────────────────────────────────────

    /**
     * Constructs the CSV line for writing to reviews.txt.
     * The comment field is placed last so any embedded commas do not
     * corrupt the earlier fields when parsed with split(",", 5).
     *
     * Format: reviewId,userId,movieId,rating,comment
     *
     * @param review  The Review object to serialize.
     * @return        CSV string.
     */
    private String buildCsvLine(Review review) {
        // Sanitize comment: replace any actual commas to avoid CSV breaking
        String safeComment = review.getComment() != null
                ? review.getComment().replace(",", ";")
                : "";
        return review.getReviewId() + ","
                + review.getUserId() + ","
                + review.getMovieId() + ","
                + review.getRating() + ","
                + safeComment;
    }

    // ─────────────────────────────────────────────────────────────
    //  PRIVATE — Parse a CSV line into a Review object
    // ─────────────────────────────────────────────────────────────

    /**
     * Parses a single CSV line from reviews.txt into a Review object.
     * Uses split(",", 5) so the comment field (index 4) can contain
     * semicolons safely even if it has had commas replaced.
     *
     * Returns null if the line is malformed (fewer than 5 fields).
     *
     * @param line  A CSV line from reviews.txt.
     * @return      A Review object, or null on error.
     */
    private Review parseLine(String line) {
        if (line == null || line.isBlank()) return null;

        String[] parts = line.split(",", 5);
        if (parts.length < 5) return null;

        Review r = new Review();
        r.setReviewId(parts[IDX_REVIEW_ID].trim());
        r.setUserId(parts[IDX_USER_ID].trim());
        r.setMovieId(parts[IDX_MOVIE_ID].trim());
        try {
            r.setRating(Integer.parseInt(parts[IDX_RATING].trim()));
        } catch (NumberFormatException e) {
            r.setRating(3); // default to 3 stars
        }
        r.setComment(parts[IDX_COMMENT].trim());

        return r;
    }
}
