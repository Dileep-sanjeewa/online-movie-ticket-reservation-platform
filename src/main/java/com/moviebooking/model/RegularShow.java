package com.moviebooking.model;

/**
 * RegularShow extends Showtime — demonstrates INHERITANCE + POLYMORPHISM.
 * Standard pricing with no surcharge.
 */
public class RegularShow extends Showtime {

    // Default constructor
    public RegularShow() {
        super();
    }

    // Full constructor — matches Showtime's 6-arg constructor
    public RegularShow(String showtimeId, String movieId, String hallName,
                       String showDate, String showTime, double ticketPrice) {
        super(showtimeId, movieId, hallName, showDate, showTime, ticketPrice);
    }

    // POLYMORPHISM — standard pricing (no surcharge)
    public double calculateTicketPrice() {
        return getTicketPrice(); // no surcharge for regular shows
    }
}
