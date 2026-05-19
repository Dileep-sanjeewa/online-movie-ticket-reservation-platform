package com.moviebooking.model;

/**
 * Represents a generated Ticket after payment confirmation.
 * Demonstrates ENCAPSULATION.
 */
public class Ticket {

    private String ticketId;
    private String bookingId;
    private String movieTitle;
    private String showDate;
    private String showTime;
    private String hall;
    private String seats;      // comma-separated seat numbers
    private String status;     // "Issued", "Used", "Cancelled"

    // Default constructor
    public Ticket() {}

    // Parameterized constructor
    public Ticket(String ticketId, String bookingId, String movieTitle,
                  String showDate, String showTime, String hall,
                  String seats, String status) {
        this.ticketId   = ticketId;
        this.bookingId  = bookingId;
        this.movieTitle = movieTitle;
        this.showDate   = showDate;
        this.showTime   = showTime;
        this.hall       = hall;
        this.seats      = seats;
        this.status     = status;
    }

    // Business logic: generate/issue the ticket
    public String generateTicket() {
        this.status = "Issued";
        return "Ticket " + ticketId + " issued for booking " + bookingId;
    }

    // Convert to CSV for file storage
    public String toFileString() {
        return ticketId + "," + bookingId + "," + movieTitle + ","
                + showDate + "," + showTime + "," + hall + "," + seats + "," + status;
    }

    // Parse CSV line from file
    public static Ticket fromFileString(String line) {
        String[] parts = line.split(",", 8);
        if (parts.length < 8) return null;
        return new Ticket(parts[0], parts[1], parts[2], parts[3],
                          parts[4], parts[5], parts[6], parts[7]);
    }

    // ─── Getters ────────────────────────────────────────────────
    public String getTicketId()   { return ticketId; }
    public String getBookingId()  { return bookingId; }
    public String getMovieTitle() { return movieTitle; }
    public String getShowDate()   { return showDate; }
    public String getShowTime()   { return showTime; }
    public String getHall()       { return hall; }
    public String getSeats()      { return seats; }
    public String getStatus()     { return status; }

    // ─── Setters ────────────────────────────────────────────────
    public void setTicketId(String ticketId)     { this.ticketId = ticketId; }
    public void setBookingId(String bookingId)   { this.bookingId = bookingId; }
    public void setMovieTitle(String movieTitle) { this.movieTitle = movieTitle; }
    public void setShowDate(String showDate)     { this.showDate = showDate; }
    public void setShowTime(String showTime)     { this.showTime = showTime; }
    public void setHall(String hall)             { this.hall = hall; }
    public void setSeats(String seats)           { this.seats = seats; }
    public void setStatus(String status)         { this.status = status; }
}
