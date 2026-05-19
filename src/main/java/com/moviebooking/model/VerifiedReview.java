package com.moviebooking.model;

/**
 * VerifiedReview extends Review — demonstrates INHERITANCE + POLYMORPHISM.
 * Only users who have a confirmed booking for that movie can post a verified review.
 */
public class VerifiedReview extends Review {

    private String bookingId; // proof of purchase

    public VerifiedReview() { super(); }

    public VerifiedReview(String reviewId, String userId, String movieId,
                          int rating, String comment, String bookingId) {
        super(reviewId, userId, movieId, rating, comment);
        this.bookingId = bookingId;
    }

    // POLYMORPHISM — verified display format (shows badge)
    public String displayReview() {
        return "[✔ Verified Purchase] User " + getUserId() + " rated Movie " + getMovieId()
                + " — " + getRating() + "/5: " + getComment();
    }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
}
