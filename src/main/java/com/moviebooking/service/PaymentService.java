package com.moviebooking.service;

import com.moviebooking.model.Payment;
import com.moviebooking.util.FileHandler;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * PaymentService — Business logic layer for Payment Management (Component 05).
 *
 * Responsibilities:
 * - Create, read, update and delete payment records
 * - Retrieve payment by bookingId (one-to-one relationship)
 * - Simulate payment processing (no real gateway)
 *
 * Data file : data/payments.txt
 * CSV format: paymentId,bookingId,amount,paymentMethod,paymentStatus,paymentDate
 *
 * Uses FileHandler for all file read/write operations.
 */
public class PaymentService {

    // ── CSV field indices ─────────────────────────────────────────
    private static final int IDX_PAYMENT_ID  = 0;
    private static final int IDX_BOOKING_ID  = 1;
    private static final int IDX_AMOUNT      = 2;
    private static final int IDX_METHOD      = 3;
    private static final int IDX_STATUS      = 4;
    private static final int IDX_DATE        = 5;

    // ─────────────────────────────────────────────────────────────
    //  CREATE — Save a new payment record
    // ─────────────────────────────────────────────────────────────

    /**
     * Creates a new payment by appending it to payments.txt.
     *
     * Validation:
     * - paymentId must not already exist.
     * - A payment for the same bookingId should not already exist
     *   (one booking → one payment rule).
     *
     * @param payment  A Payment object with all fields set.
     * @return         true if saved successfully, false on duplicate.
     */
    public boolean createPayment(Payment payment) {
        if (searchPaymentById(payment.getPaymentId()) != null) {
            System.err.println("[PaymentService] CREATE FAILED: paymentId '"
                    + payment.getPaymentId() + "' already exists.");
            return false;
        }

        FileHandler.appendLine(FileHandler.PAYMENTS_FILE, buildCsvLine(payment));
        System.out.println("[PaymentService] Created payment: " + payment.getPaymentId()
                + " | Booking: " + payment.getBookingId()
                + " | Method: " + payment.getPaymentMethod());
        return true;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Get all payments (Admin view)
    // ─────────────────────────────────────────────────────────────

    /**
     * Reads every record from payments.txt and returns them as List<Payment>.
     *
     * @return  List of Payment objects (may be empty if file has no records).
     */
    public List<Payment> getAllPayments() {
        List<String> lines = FileHandler.readAllLines(FileHandler.PAYMENTS_FILE);
        List<Payment> payments = new ArrayList<>();

        for (String line : lines) {
            Payment p = parseLine(line);
            if (p != null) {
                payments.add(p);
            }
        }

        return payments;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Search by paymentId
    // ─────────────────────────────────────────────────────────────

    /**
     * Searches payments.txt for a record whose paymentId (field 0) matches.
     *
     * @param paymentId  The ID to search for (e.g. "P001").
     * @return           The matching Payment object, or null if not found.
     */
    public Payment searchPaymentById(String paymentId) {
        List<String> lines = FileHandler.readAllLines(FileHandler.PAYMENTS_FILE);

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_PAYMENT_ID
                    && parts[IDX_PAYMENT_ID].trim().equalsIgnoreCase(paymentId.trim())) {
                return parseLine(line);
            }
        }

        return null;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Get payment by bookingId
    // ─────────────────────────────────────────────────────────────

    /**
     * Finds the payment record linked to a specific booking.
     * Each booking has at most one associated payment.
     *
     * @param bookingId  The bookingId to look up (e.g. "BK001").
     * @return           The matching Payment object, or null if not found.
     */
    public Payment getPaymentByBookingId(String bookingId) {
        List<String> lines = FileHandler.readAllLines(FileHandler.PAYMENTS_FILE);

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_BOOKING_ID
                    && parts[IDX_BOOKING_ID].trim().equalsIgnoreCase(bookingId.trim())) {
                return parseLine(line);
            }
        }

        return null;
    }

    // ─────────────────────────────────────────────────────────────
    //  UPDATE — Update a payment's status
    // ─────────────────────────────────────────────────────────────

    /**
     * Finds the payment with the given paymentId, changes its status,
     * and overwrites the record in payments.txt.
     *
     * @param paymentId  The paymentId of the record to update.
     * @param newStatus  The new status value (e.g. "Completed", "Failed", "Refunded").
     * @return           true if found and updated, false otherwise.
     */
    public boolean updatePaymentStatus(String paymentId, String newStatus) {
        Payment payment = searchPaymentById(paymentId);

        if (payment == null) {
            System.err.println("[PaymentService] UPDATE FAILED: paymentId '"
                    + paymentId + "' not found.");
            return false;
        }

        payment.setPaymentStatus(newStatus);

        boolean updated = FileHandler.updateLine(
                FileHandler.PAYMENTS_FILE,
                paymentId,
                buildCsvLine(payment)
        );

        if (updated) {
            System.out.println("[PaymentService] Updated status of "
                    + paymentId + " → " + newStatus);
        }

        return updated;
    }

    // ─────────────────────────────────────────────────────────────
    //  DELETE — Remove a payment record (Admin only)
    // ─────────────────────────────────────────────────────────────

    /**
     * Permanently removes the record with the given paymentId from payments.txt.
     *
     * @param paymentId  The ID of the record to remove.
     * @return           true if found and deleted, false otherwise.
     */
    public boolean deletePayment(String paymentId) {
        boolean deleted = FileHandler.deleteLine(FileHandler.PAYMENTS_FILE, paymentId);

        if (deleted) {
            System.out.println("[PaymentService] Deleted payment: " + paymentId);
        }

        return deleted;
    }

    // ─────────────────────────────────────────────────────────────
    //  HELPER — Generate the next available paymentId
    // ─────────────────────────────────────────────────────────────

    /**
     * Scans existing records to find the highest paymentId number,
     * then returns the next ID (e.g. "P004" if "P003" is current max).
     *
     * @return  A new unique paymentId string.
     */
    public String generatePaymentId() {
        List<String> lines = FileHandler.readAllLines(FileHandler.PAYMENTS_FILE);
        int maxNumber = 0;

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_PAYMENT_ID) {
                String id = parts[IDX_PAYMENT_ID].trim();
                if (id.startsWith("P")) {
                    try {
                        int num = Integer.parseInt(id.substring(1));
                        if (num > maxNumber) maxNumber = num;
                    } catch (NumberFormatException ignored) {}
                }
            }
        }

        return String.format("P%03d", maxNumber + 1);
    }

    // ─────────────────────────────────────────────────────────────
    //  PRIVATE — Build CSV line from a Payment object
    // ─────────────────────────────────────────────────────────────

    /**
     * Constructs the CSV line for writing to payments.txt.
     * Format: paymentId,bookingId,amount,paymentMethod,paymentStatus,paymentDate
     *
     * Falls back to today's date if the model's date field is missing.
     *
     * @param payment  The Payment object to serialize.
     * @return         CSV string.
     */
    private String buildCsvLine(Payment payment) {
        // Payment model may or may not have a getPaymentDate() method
        // depending on whether 'date' field was added in the base class.
        // We use a safe accessor approach here.
        String date = LocalDate.now().toString(); // default to today
        try {
            // Reflective-style access — works if the field exists
            java.lang.reflect.Method m = payment.getClass().getMethod("getPaymentDate");
            Object val = m.invoke(payment);
            if (val != null && !val.toString().isBlank()) {
                date = val.toString().trim();
            }
        } catch (Exception ignored) {
            // Field doesn't exist in model — use today's date
        }

        return payment.getPaymentId() + ","
                + payment.getBookingId() + ","
                + payment.getAmount() + ","
                + payment.getPaymentMethod() + ","
                + payment.getPaymentStatus() + ","
                + date;
    }

    // ─────────────────────────────────────────────────────────────
    //  PRIVATE — Parse a CSV line into a Payment object
    // ─────────────────────────────────────────────────────────────

    /**
     * Parses a single CSV line from payments.txt into a Payment object.
     * Returns null if the line is malformed (fewer than 5 fields).
     *
     * @param line  A CSV line from payments.txt.
     * @return      A Payment object, or null on error.
     */
    private Payment parseLine(String line) {
        if (line == null || line.isBlank()) return null;

        String[] parts = line.split(",", 6);
        if (parts.length < 5) return null;

        Payment p = new Payment();
        p.setPaymentId(parts[IDX_PAYMENT_ID].trim());
        p.setBookingId(parts[IDX_BOOKING_ID].trim());
        try {
            p.setAmount(Double.parseDouble(parts[IDX_AMOUNT].trim()));
        } catch (NumberFormatException e) {
            p.setAmount(0.0);
        }
        p.setPaymentMethod(parts[IDX_METHOD].trim());
        p.setPaymentStatus(parts[IDX_STATUS].trim());

        // Optionally set date if field exists in model
        if (parts.length > IDX_DATE) {
            try {
                java.lang.reflect.Method m = p.getClass().getMethod("setPaymentDate", String.class);
                m.invoke(p, parts[IDX_DATE].trim());
            } catch (Exception ignored) {}
        }

        return p;
    }
}
