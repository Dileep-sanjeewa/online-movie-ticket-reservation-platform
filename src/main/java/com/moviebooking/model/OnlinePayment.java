package com.moviebooking.model;

/**
 * OnlinePayment extends Payment — demonstrates INHERITANCE + POLYMORPHISM.
 */
public class OnlinePayment extends Payment {

    private String transactionRef; // simulated online transaction reference

    public OnlinePayment() {
        super();
    }

    public OnlinePayment(String paymentId, String bookingId, double amount,
            String status, String transactionRef) {
        super(paymentId, bookingId, amount, "Online", status);
        this.transactionRef = transactionRef;
    }

    /** Online-specific payment processing (simulated). */
    public String processPayment() {
        markAsPaid();
        return "Online payment of LKR " + getAmount()
                + " completed. Transaction Ref: " + transactionRef;
    }

    public String getTransactionRef() {
        return transactionRef;
    }

    public void setTransactionRef(String transactionRef) {
        this.transactionRef = transactionRef;
    }
}
