package com.moviebooking.model;

/**
 * Booking — Represents a seat reservation made by a Customer.
 *
 * OOP Concepts Applied:
 * - ENCAPSULATION : All fields are private; accessed via public
 * getters/setters.
 *
 * File format (CSV):
 * bookingId,userId,movieId,showtimeId,selectedSeats,numberOfTickets,totalAmount,status
 */
public class Booking {

    // ── Private fields (Encapsulation) ────────────────────────────
    private String bookingId;
    private String userId;
    private String movieId;
    private String showtimeId;
    private String selectedSeats; // e.g. "A1,A2,B3"
    private int numberOfTickets;
    private double totalAmount;
    private String status; // "Confirmed", "Cancelled", "Pending"

    // ── Default Constructor ───────────────────────────────────────
    public Booking() {
    }

    // ── Parameterized Constructor ─────────────────────────────────
    public Booking(String bookingId, String userId, String movieId, String showtimeId,
            String selectedSeats, int numberOfTickets,
            double totalAmount, String status) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.movieId = movieId;
        this.showtimeId = showtimeId;
        this.selectedSeats = selectedSeats;
        this.numberOfTickets = numberOfTickets;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    // ── Business Logic Methods ────────────────────────────────────
    /** Marks this booking as Confirmed. */
    public void confirmBooking() {
        this.status = "Confirmed";
    }

    /** Marks this booking as Cancelled. */
    public void cancelBooking() {
        this.status = "Cancelled";
    }

    // ── toString() — CSV for file writing ─────────────────────────
    @Override
    public String toString() {
        return bookingId + "," + userId + "," + movieId + "," + showtimeId + ","
                + selectedSeats + "," + numberOfTickets + "," + totalAmount + "," + status;
    }

    // ── fromString() — Rebuild Booking from a CSV line ────────────
    /**
     * Parses a CSV line from bookings.txt and returns a Booking object.
     * Expected format:
     * bookingId,userId,movieId,showtimeId,selectedSeats,numberOfTickets,totalAmount,status
     */
    public static Booking fromString(String csvLine) {
        String[] parts = csvLine.trim().split(",", 8);
        if (parts.length < 8)
            return null;

        Booking b = new Booking();
        b.setBookingId(parts[0]);
        b.setUserId(parts[1]);
        b.setMovieId(parts[2]);
        b.setShowtimeId(parts[3]);
        b.setSelectedSeats(parts[4]);
        try {
            b.setNumberOfTickets(Integer.parseInt(parts[5].trim()));
        } catch (NumberFormatException e) {
            b.setNumberOfTickets(0);
        }
        try {
            b.setTotalAmount(Double.parseDouble(parts[6].trim()));
        } catch (NumberFormatException e) {
            b.setTotalAmount(0.0);
        }
        b.setStatus(parts[7]);
        return b;
    }

    // ── Getters ───────────────────────────────────────────────────
    public String getBookingId() {
        return bookingId;
    }

    public String getUserId() {
        return userId;
    }

    public String getMovieId() {
        return movieId;
    }

    public String getShowtimeId() {
        return showtimeId;
    }

    public String getSelectedSeats() {
        return selectedSeats;
    }

    public int getNumberOfTickets() {
        return numberOfTickets;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    // ── Setters ───────────────────────────────────────────────────
    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setMovieId(String movieId) {
        this.movieId = movieId;
    }

    public void setShowtimeId(String showtimeId) {
        this.showtimeId = showtimeId;
    }

    public void setSelectedSeats(String selectedSeats) {
        this.selectedSeats = selectedSeats;
    }

    public void setNumberOfTickets(int numberOfTickets) {
        this.numberOfTickets = numberOfTickets;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
