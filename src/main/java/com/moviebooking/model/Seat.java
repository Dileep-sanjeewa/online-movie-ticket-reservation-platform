package com.moviebooking.model;

/**
 * Represents a single Seat in a theatre for a showtime.
 * Demonstrates ENCAPSULATION and ABSTRACTION.
 */
public class Seat {

    private String seatNo;      // e.g. "A1", "B3"
    private String showId;
    private String status;      // "Available" or "Reserved"

    // Default constructor
    public Seat() {}

    // Parameterized constructor
    public Seat(String seatNo, String showId, String status) {
        this.seatNo  = seatNo;
        this.showId  = showId;
        this.status  = status;
    }

    // Check if the seat is available
    public boolean isAvailable() {
        return "Available".equalsIgnoreCase(this.status);
    }

    // Reserve the seat
    public void reserveSeat() {
        this.status = "Reserved";
    }

    // Release the seat back to available
    public void releaseSeat() {
        this.status = "Available";
    }

    // Convert to CSV for file storage
    public String toFileString() {
        return showId + "," + seatNo + "," + status;
    }

    // Parse CSV line from file
    public static Seat fromFileString(String line) {
        String[] parts = line.split(",", 3);
        if (parts.length < 3) return null;
        return new Seat(parts[1], parts[0], parts[2]);
    }

    // ─── Getters ────────────────────────────────────────────────
    public String getSeatNo() { return seatNo; }
    public String getShowId() { return showId; }
    public String getStatus() { return status; }

    // ─── Setters ────────────────────────────────────────────────
    public void setSeatNo(String seatNo) { this.seatNo = seatNo; }
    public void setShowId(String showId) { this.showId = showId; }
    public void setStatus(String status) { this.status = status; }
}
