package com.moviebooking.model;

/**
 * Showtime — Represents a scheduled movie show session.
 *
 * OOP Concepts Applied:
 * - ENCAPSULATION : All fields are private; accessed via public getters/setters.
 *
 * File format (CSV):
 *   showtimeId,movieId,hallName,showDate,showTime,ticketPrice
 */
public class Showtime {

    // ── Private fields (Encapsulation) ────────────────────────────
    private String showtimeId;
    private String movieId;
    private String hallName;
    private String showDate;       // e.g. "2026-05-20"
    private String showTime;       // e.g. "18:30"
    private double ticketPrice;    // base price in LKR

    // ── Default Constructor ───────────────────────────────────────
    public Showtime() {}

    // ── Parameterized Constructor ─────────────────────────────────
    public Showtime(String showtimeId, String movieId, String hallName,
                    String showDate, String showTime, double ticketPrice) {
        this.showtimeId  = showtimeId;
        this.movieId     = movieId;
        this.hallName    = hallName;
        this.showDate    = showDate;
        this.showTime    = showTime;
        this.ticketPrice = ticketPrice;
    }

    // ── toString() — CSV for file writing ─────────────────────────
    @Override
    public String toString() {
        return showtimeId + "," + movieId + "," + hallName + ","
                + showDate + "," + showTime + "," + ticketPrice;
    }

    // ── fromString() — Rebuild Showtime from a CSV line ──────────
    /**
     * Parses a CSV line from showtimes.txt and returns a Showtime object.
     * Expected format:
     *   showtimeId,movieId,hallName,showDate,showTime,ticketPrice
     */
    public static Showtime fromString(String csvLine) {
        String[] parts = csvLine.trim().split(",", 6);
        if (parts.length < 6) return null;

        Showtime s = new Showtime();
        s.setShowtimeId(parts[0]);
        s.setMovieId(parts[1]);
        s.setHallName(parts[2]);
        s.setShowDate(parts[3]);
        s.setShowTime(parts[4]);
        try { s.setTicketPrice(Double.parseDouble(parts[5].trim())); }
        catch (NumberFormatException e) { s.setTicketPrice(0.0); }
        return s;
    }

    // ── Getters ───────────────────────────────────────────────────
    public String getShowtimeId()  { return showtimeId; }
    public String getMovieId()     { return movieId; }
    public String getHallName()    { return hallName; }
    public String getShowDate()    { return showDate; }
    public String getShowTime()    { return showTime; }
    public double getTicketPrice() { return ticketPrice; }

    // ── Setters ───────────────────────────────────────────────────
    public void setShowtimeId(String showtimeId)   { this.showtimeId  = showtimeId; }
    public void setMovieId(String movieId)         { this.movieId     = movieId; }
    public void setHallName(String hallName)       { this.hallName    = hallName; }
    public void setShowDate(String showDate)       { this.showDate    = showDate; }
    public void setShowTime(String showTime)       { this.showTime    = showTime; }
    public void setTicketPrice(double ticketPrice) { this.ticketPrice = ticketPrice; }
}
