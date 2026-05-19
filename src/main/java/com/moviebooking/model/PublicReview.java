package com.moviebooking.model;

/**
 * PublicReview extends Review — demonstrates INHERITANCE + POLYMORPHISM.
 * Any registered customer can post a public review.
 */
public class PublicReview extends Review {

    public PublicReview() { super(); }

    public PublicReview(String reviewId, String userId, String movieId,
                        int rating, String comment) {
        super(reviewId, userId, movieId, rating, comment);
    }

    // POLYMORPHISM — public display format
    public String displayReview() {
        return "[Public Review] User " + getUserId() + " rated Movie " + getMovieId()
                + " — " + getRating() + "/5: " + getComment();
    }
}
