package com.moviebooking.model;

/**
 * SpecialShow extends Showtime — demonstrates INHERITANCE + POLYMORPHISM.
 * Special shows (3D, IMAX, premiere) have a surcharge on ticket price.
 */
public class SpecialShow extends Showtime {

    private double surchargePercent; // e.g. 20.0 means 20% surcharge
    private String showType;         // "3D", "IMAX", "Premiere"

    // Default constructor
    public SpecialShow() {
        super();
        this.surchargePercent = 20.0;
        this.showType = "Special";
    }

    // Full constructor — matches Showtime's 6-arg constructor + extras
    public SpecialShow(String showtimeId, String movieId, String hallName,
                       String showDate, String showTime, double ticketPrice,
                       double surchargePercent, String showType) {
        super(showtimeId, movieId, hallName, showDate, showTime, ticketPrice);
        this.surchargePercent = surchargePercent;
        this.showType = showType;
    }

    // POLYMORPHISM — applies surcharge for special shows
    public double calculateTicketPrice() {
        return getTicketPrice() * (1 + surchargePercent / 100.0);
    }

    // ─── Getter / Setter ────────────────────────────────────────
    public double getSurchargePercent() { return surchargePercent; }
    public String getShowType()         { return showType; }
    public void setSurchargePercent(double surchargePercent) { this.surchargePercent = surchargePercent; }
    public void setShowType(String showType) { this.showType = showType; }
}
