package com.moviebooking.model;

/**
 * Payment — Represents a payment transaction for a Booking.
 *
 * OOP Concepts Applied:
 * - ENCAPSULATION : All fields are private; accessed via public
 * getters/setters.
 *
 * File format (CSV):
 * paymentId,bookingId,amount,paymentMethod,paymentStatus
 */
public class Payment {

    // ── Private fields (Encapsulation) ────────────────────────────
    private String paymentId;
    private String bookingId;
    private double amount;
    private String paymentMethod; // "Card", "Cash", "Online"
    private String paymentStatus; // "Pending", "Paid", "Failed", "Refunded"

    // ── Default Constructor ───────────────────────────────────────
    public Payment() {
    }

    // ── Parameterized Constructor ─────────────────────────────────
    public Payment(String paymentId, String bookingId, double amount,
            String paymentMethod, String paymentStatus) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
    }

    // ── Business Logic Methods ────────────────────────────────────
    /** Marks this payment as Paid. */
    public void markAsPaid() {
        this.paymentStatus = "Paid";
    }

    /** Marks this payment as Failed. */
    public void markAsFailed() {
        this.paymentStatus = "Failed";
    }

    /** Marks this payment as Refunded. */
    public void markAsRefunded() {
        this.paymentStatus = "Refunded";
    }

    // ── toString() — CSV for file writing ─────────────────────────
    @Override
    public String toString() {
        return paymentId + "," + bookingId + "," + amount + ","
                + paymentMethod + "," + paymentStatus;
    }

    // ── fromString() — Rebuild Payment from a CSV line ────────────
    /**
     * Parses a CSV line from payments.txt and returns a Payment object.
     * Expected format:
     * paymentId,bookingId,amount,paymentMethod,paymentStatus
     */
    public static Payment fromString(String csvLine) {
        String[] parts = csvLine.trim().split(",", 5);
        if (parts.length < 5)
            return null;

        Payment p = new Payment();
        p.setPaymentId(parts[0]);
        p.setBookingId(parts[1]);
        try {
            p.setAmount(Double.parseDouble(parts[2].trim()));
        } catch (NumberFormatException e) {
            p.setAmount(0.0);
        }
        p.setPaymentMethod(parts[3]);
        p.setPaymentStatus(parts[4]);
        return p;
    }

    // ── Getters ───────────────────────────────────────────────────
    public String getPaymentId() {
        return paymentId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public double getAmount() {
        return amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    // ── Setters ───────────────────────────────────────────────────
    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}
