package com.moviebooking.model;

/**
 * CashPayment extends Payment — demonstrates INHERITANCE + POLYMORPHISM.
 */
public class CashPayment extends Payment {

    public CashPayment() {
        super();
    }

    public CashPayment(String paymentId, String bookingId, double amount,
            String status) {
        super(paymentId, bookingId, amount, "Cash", status);
    }

    /** Cash-specific payment processing (simulated). */
    public String processPayment() {
        markAsPaid();
        return "Cash payment of LKR " + getAmount()
                + " received at counter. Booking confirmed.";
    }
}
