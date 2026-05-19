package com.moviebooking.service;

import com.moviebooking.model.Booking;
import com.moviebooking.util.FileHandler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * BookingService — Business logic layer for Booking Management (Component 04).
 *
 * Responsibilities:
 * - Create, read, update and cancel bookings
 * - Check seat availability for a given showtime
 * - Calculate total amount from ticket count and price
 *
 * Data file : data/bookings.txt
 * CSV format: bookingId,userId,movieId,showtimeId,selectedSeats,
 *             numberOfTickets,totalAmount,status
 *
 * Seat format in file: seats are stored as a dash-separated string
 *   e.g. "A1-A2-B3"
 *
 * Uses FileHandler for all file read/write operations.
 */
public class BookingService {

    // ── CSV field indices ─────────────────────────────────────────
    private static final int IDX_BOOKING_ID      = 0;
    private static final int IDX_USER_ID         = 1;
    private static final int IDX_MOVIE_ID        = 2;
    private static final int IDX_SHOWTIME_ID     = 3;
    private static final int IDX_SELECTED_SEATS  = 4;
    private static final int IDX_NUM_TICKETS     = 5;
    private static final int IDX_TOTAL_AMOUNT    = 6;
    private static final int IDX_STATUS          = 7;

    // All valid seats in the theatre
    public static final String[] ALL_SEATS = {
        "A1","A2","A3","A4","A5",
        "B1","B2","B3","B4","B5",
        "C1","C2","C3","C4","C5"
    };

    // ─────────────────────────────────────────────────────────────
    //  CREATE — Create a new booking
    // ─────────────────────────────────────────────────────────────

    /**
     * Creates a new booking after validating that all selected seats
     * are still available for the given showtime.
     *
     * @param booking  A Booking object with all fields set.
     * @return         true if booking was saved successfully,
     *                 false if seats conflict or ID already exists.
     */
    public boolean createBooking(Booking booking) {
        // Guard: reject duplicate bookingId
        if (searchBookingById(booking.getBookingId()) != null) {
            System.err.println("[BookingService] CREATE FAILED: bookingId '"
                    + booking.getBookingId() + "' already exists.");
            return false;
        }

        // Guard: check seat availability
        boolean seatsAvailable = checkSeatAvailability(
                booking.getShowtimeId(), booking.getSelectedSeats());

        if (!seatsAvailable) {
            System.err.println("[BookingService] CREATE FAILED: one or more selected seats "
                    + "are already booked for showtime " + booking.getShowtimeId());
            return false;
        }

        FileHandler.appendLine(FileHandler.BOOKINGS_FILE, booking.toString());
        System.out.println("[BookingService] Created booking: " + booking.getBookingId()
                + " | Seats: " + booking.getSelectedSeats());
        return true;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Get all bookings (Admin view)
    // ─────────────────────────────────────────────────────────────

    /**
     * Reads every record from bookings.txt and returns them as List<Booking>.
     *
     * @return  List of Booking objects (may be empty if file has no records).
     */
    public List<Booking> getAllBookings() {
        List<String> lines = FileHandler.readAllLines(FileHandler.BOOKINGS_FILE);
        List<Booking> bookings = new ArrayList<>();

        for (String line : lines) {
            Booking b = parseLine(line);
            if (b != null) {
                bookings.add(b);
            }
        }

        return bookings;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Get bookings for a specific user (Customer view)
    // ─────────────────────────────────────────────────────────────

    /**
     * Returns all bookings whose userId (field 1) matches the given userId.
     *
     * @param userId  The userId to filter by (e.g. "U001").
     * @return        List of that user's Booking objects.
     */
    public List<Booking> getBookingsByUserId(String userId) {
        List<String> lines = FileHandler.readAllLines(FileHandler.BOOKINGS_FILE);
        List<Booking> results = new ArrayList<>();

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_USER_ID
                    && parts[IDX_USER_ID].trim().equalsIgnoreCase(userId.trim())) {
                Booking b = parseLine(line);
                if (b != null) {
                    results.add(b);
                }
            }
        }

        return results;
    }

    // ─────────────────────────────────────────────────────────────
    //  READ — Search by bookingId
    // ─────────────────────────────────────────────────────────────

    /**
     * Searches bookings.txt for a record whose bookingId (field 0) matches.
     *
     * @param bookingId  The ID to search for (e.g. "BK001").
     * @return           The matching Booking object, or null if not found.
     */
    public Booking searchBookingById(String bookingId) {
        List<String> lines = FileHandler.readAllLines(FileHandler.BOOKINGS_FILE);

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
    //  UPDATE — Update an existing booking record
    // ─────────────────────────────────────────────────────────────

    /**
     * Replaces the existing record for booking.getBookingId() with the
     * updated CSV from booking.toString().
     *
     * @param booking  The updated Booking object.
     * @return         true if found and updated, false otherwise.
     */
    public boolean updateBooking(Booking booking) {
        boolean updated = FileHandler.updateLine(
                FileHandler.BOOKINGS_FILE,
                booking.getBookingId(),
                booking.toString()
        );

        if (updated) {
            System.out.println("[BookingService] Updated booking: " + booking.getBookingId());
        }

        return updated;
    }

    // ─────────────────────────────────────────────────────────────
    //  CANCEL — Mark a booking as Cancelled
    // ─────────────────────────────────────────────────────────────

    /**
     * Finds the booking with the given bookingId and sets its status
     * to "Cancelled", then overwrites the record in bookings.txt.
     *
     * @param bookingId  The bookingId to cancel.
     * @return           true if successfully cancelled, false if not found.
     */
    public boolean cancelBooking(String bookingId) {
        Booking booking = searchBookingById(bookingId);

        if (booking == null) {
            System.err.println("[BookingService] CANCEL FAILED: bookingId '"
                    + bookingId + "' not found.");
            return false;
        }

        booking.cancelBooking();  // sets status = "Cancelled" (method on Booking model)

        boolean updated = FileHandler.updateLine(
                FileHandler.BOOKINGS_FILE,
                bookingId,
                booking.toString()
        );

        if (updated) {
            System.out.println("[BookingService] Cancelled booking: " + bookingId);
        }

        return updated;
    }

    // ─────────────────────────────────────────────────────────────
    //  VALIDATE — Check if selected seats are available
    // ─────────────────────────────────────────────────────────────

    /**
     * Checks whether ALL of the given selectedSeats are still available
     * for the specified showtime (i.e., not already in any active booking).
     *
     * Seats are stored as a dash-separated string: "A1-A2-B3"
     *
     * @param showtimeId    The showtime to check against.
     * @param selectedSeats Dash-separated seat string (e.g. "A1-A2").
     * @return              true if ALL seats are free, false if any are taken.
     */
    public boolean checkSeatAvailability(String showtimeId, String selectedSeats) {
        Set<String> bookedSeats = getBookedSeatsForShowtime(showtimeId);

        // Split selected seats and check each one
        String[] requested = selectedSeats.split("-");
        for (String seat : requested) {
            if (bookedSeats.contains(seat.trim())) {
                System.err.println("[BookingService] Seat " + seat.trim()
                        + " is already booked for showtime " + showtimeId);
                return false;
            }
        }

        return true;
    }

    // ─────────────────────────────────────────────────────────────
    //  CALCULATE — Total booking amount
    // ─────────────────────────────────────────────────────────────

    /**
     * Calculates the total amount for a booking.
     *
     * @param numberOfTickets  Number of seats selected.
     * @param ticketPrice      Price per ticket (from Showtime).
     * @return                 Total amount (numberOfTickets × ticketPrice).
     */
    public double calculateTotalAmount(int numberOfTickets, double ticketPrice) {
        return numberOfTickets * ticketPrice;
    }

    // ─────────────────────────────────────────────────────────────
    //  HELPER — Get all booked seats for a showtime
    // ─────────────────────────────────────────────────────────────

    /**
     * Reads all bookings for the given showtimeId that are NOT cancelled,
     * and collects all their selected seats into a Set.
     *
     * Used by checkSeatAvailability() and the booking form to grey out taken seats.
     *
     * @param showtimeId  The showtime to check.
     * @return            Set of already-booked seat labels (e.g. {"A1","A2","B3"}).
     */
    public Set<String> getBookedSeatsForShowtime(String showtimeId) {
        List<String> lines = FileHandler.readAllLines(FileHandler.BOOKINGS_FILE);
        Set<String> bookedSeats = new HashSet<>();

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length <= IDX_STATUS) continue;

            String lineShowtimeId = parts[IDX_SHOWTIME_ID].trim();
            String status         = parts[IDX_STATUS].trim();

            // Only count active (non-cancelled) bookings
            if (lineShowtimeId.equalsIgnoreCase(showtimeId)
                    && !"Cancelled".equalsIgnoreCase(status)) {

                String seatsField = parts[IDX_SELECTED_SEATS].trim();
                // Split by dash and add each seat to the set
                for (String seat : seatsField.split("-")) {
                    if (!seat.isBlank()) {
                        bookedSeats.add(seat.trim());
                    }
                }
            }
        }

        return bookedSeats;
    }

    // ─────────────────────────────────────────────────────────────
    //  HELPER — Generate the next available bookingId
    // ─────────────────────────────────────────────────────────────

    /**
     * Scans existing records to find the highest bookingId number,
     * then returns the next ID (e.g. "BK005" if "BK004" is current max).
     *
     * @return  A new unique bookingId string.
     */
    public String generateBookingId() {
        List<String> lines = FileHandler.readAllLines(FileHandler.BOOKINGS_FILE);
        int maxNumber = 0;

        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length > IDX_BOOKING_ID) {
                String id = parts[IDX_BOOKING_ID].trim();
                if (id.startsWith("BK")) {
                    try {
                        int num = Integer.parseInt(id.substring(2));
                        if (num > maxNumber) maxNumber = num;
                    } catch (NumberFormatException ignored) {}
                }
            }
        }

        return String.format("BK%03d", maxNumber + 1);
    }

    // ─────────────────────────────────────────────────────────────
    //  PRIVATE — Parse a CSV line into a Booking object
    // ─────────────────────────────────────────────────────────────

    /**
     * Parses a single CSV line from bookings.txt into a Booking object.
     * Returns null if the line is malformed (fewer than 8 fields).
     *
     * @param line  A CSV line from bookings.txt.
     * @return      A Booking object, or null on error.
     */
    private Booking parseLine(String line) {
        if (line == null || line.isBlank()) return null;

        String[] parts = line.split(",", 8);
        if (parts.length < 8) return null;

        Booking b = new Booking();
        b.setBookingId(parts[IDX_BOOKING_ID].trim());
        b.setUserId(parts[IDX_USER_ID].trim());
        b.setMovieId(parts[IDX_MOVIE_ID].trim());
        b.setShowtimeId(parts[IDX_SHOWTIME_ID].trim());
        b.setSelectedSeats(parts[IDX_SELECTED_SEATS].trim());
        try {
            b.setNumberOfTickets(Integer.parseInt(parts[IDX_NUM_TICKETS].trim()));
        } catch (NumberFormatException e) {
            b.setNumberOfTickets(0);
        }
        try {
            b.setTotalAmount(Double.parseDouble(parts[IDX_TOTAL_AMOUNT].trim()));
        } catch (NumberFormatException e) {
            b.setTotalAmount(0.0);
        }
        b.setStatus(parts[IDX_STATUS].trim());

        return b;
    }
}
