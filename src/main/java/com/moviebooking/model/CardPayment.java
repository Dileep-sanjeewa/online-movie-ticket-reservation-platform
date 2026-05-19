package com.moviebooking.model;

/**
 * CardPayment extends Payment — demonstrates INHERITANCE + POLYMORPHISM.
 */
public class CardPayment extends Payment {

    private String cardLastFour; // last 4 digits of card (simulated)

    public CardPayment() {
        super();
    }

    public CardPayment(String paymentId, String bookingId, double amount,
            String status, String cardLastFour) {
        super(paymentId, bookingId, amount, "Card", status);
        this.cardLastFour = cardLastFour;
    }

    // POLYMORPHISM — card-specific display
    @Override
    public String toString() {
        return super.toString() + ",CardEnding:" + cardLastFour;
    }

    /** Card-specific payment processing (simulated). */
    public String processPayment() {
        markAsPaid();
        return "Card payment of LKR " + getAmount()
                + " processed successfully. Card ending: " + cardLastFour;
    }

    public String getCardLastFour() {
        return cardLastFour;
    }

    public void setCardLastFour(String cardLastFour) {
        this.cardLastFour = cardLastFour;
    }
}
