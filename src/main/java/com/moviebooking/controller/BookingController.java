package com.moviebooking.controller;

import com.moviebooking.model.Booking;
import com.moviebooking.model.Movie;
import com.moviebooking.model.Showtime;
import com.moviebooking.service.BookingService;
import com.moviebooking.service.MovieService;
import com.moviebooking.service.ShowtimeService;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Set;

/**
 * BookingController — Handles all HTTP requests for Booking Management (Component 04).
 *
 * Routes:
 *   GET  /bookings                  → Admin: list all bookings
 *   GET  /bookings/create           → Show seat selection form
 *   GET  /bookings/new              → Alias → /bookings/create (from showtime-list)
 *   POST /bookings/create           → Save new booking
 *   GET  /bookings/my               → Customer: my bookings
 *   GET  /bookings/edit/{id}        → Show edit form       (Admin only)
 *   POST /bookings/update           → Save updated booking  (Admin only)
 *   GET  /bookings/cancel/{id}      → Cancel a booking
 *   GET  /bookings/confirmation/{id}→ Booking confirmation page
 */
@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService  bookingService  = new BookingService();
    private final ShowtimeService showtimeService = new ShowtimeService();
    private final MovieService    movieService    = new MovieService();

    // ─────────────────────────────────────────────────────────────
    //  GET /bookings — Admin: list all bookings
    // ─────────────────────────────────────────────────────────────
    @GetMapping
    public String listAllBookings(HttpSession session, Model model,
                                  RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied. Admin login required.");
            return "redirect:/login";
        }

        model.addAttribute("bookings",       bookingService.getAllBookings());
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        model.addAttribute("sessionUserRole", session.getAttribute("sessionUserRole"));
        return "booking-list";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /bookings/new — Alias from showtime-list "Book Seats" button
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/new")
    public String bookingNewAlias(@RequestParam(required = false) String showtimeId,
                                  RedirectAttributes redirectAttributes) {
        if (showtimeId != null) {
            return "redirect:/bookings/create?showtimeId=" + showtimeId;
        }
        return "redirect:/movies";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /bookings/create — Show seat selection form
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/create")
    public String showCreateBookingForm(@RequestParam String showtimeId,
                                        HttpSession session, Model model,
                                        RedirectAttributes redirectAttributes) {
        // Require login
        if (session.getAttribute("sessionUserId") == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please login to book tickets.");
            return "redirect:/login";
        }

        Showtime showtime = showtimeService.searchShowtimeById(showtimeId);
        if (showtime == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Showtime not found: " + showtimeId);
            return "redirect:/movies";
        }

        Movie movie = movieService.searchMovieById(showtime.getMovieId());

        // Get already booked seats for this showtime
        Set<String> bookedSeats = bookingService.getBookedSeatsForShowtime(showtimeId);

        model.addAttribute("showtime",        showtime);
        model.addAttribute("movie",           movie);
        model.addAttribute("bookedSeats",     bookedSeats);
        model.addAttribute("allSeats",        BookingService.ALL_SEATS);
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        return "create-booking";
    }

    // ─────────────────────────────────────────────────────────────
    //  POST /bookings/create — Save new booking
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/create")
    public String processCreateBooking(
            @RequestParam String showtimeId,
            @RequestParam String movieId,
            @RequestParam String selectedSeats,       // "A1-A2-B3" (dash-separated)
            @RequestParam int    numberOfTickets,
            @RequestParam double totalAmount,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String userId = (String) session.getAttribute("sessionUserId");

        if (userId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Session expired. Please login again.");
            return "redirect:/login";
        }

        if (selectedSeats == null || selectedSeats.isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select at least one seat.");
            return "redirect:/bookings/create?showtimeId=" + showtimeId;
        }

        String bookingId = bookingService.generateBookingId();

        Booking booking = new Booking(
                bookingId, userId, movieId, showtimeId,
                selectedSeats, numberOfTickets, totalAmount, "Confirmed"
        );

        boolean success = bookingService.createBooking(booking);

        if (success) {
            // Store booking in session for confirmation page
            session.setAttribute("lastBookingId", bookingId);
            return "redirect:/bookings/confirmation/" + bookingId;
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Booking failed — one or more seats were just taken. Please choose different seats.");
            return "redirect:/bookings/create?showtimeId=" + showtimeId;
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /bookings/confirmation/{id} — Booking confirmation page
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/confirmation/{id}")
    public String showConfirmation(@PathVariable("id") String bookingId,
                                   HttpSession session, Model model,
                                   RedirectAttributes redirectAttributes) {

        Booking booking = bookingService.searchBookingById(bookingId);
        if (booking == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Booking not found: " + bookingId);
            return "redirect:/bookings/my";
        }

        Showtime showtime = showtimeService.searchShowtimeById(booking.getShowtimeId());
        Movie    movie    = movieService.searchMovieById(booking.getMovieId());

        model.addAttribute("booking",         booking);
        model.addAttribute("showtime",        showtime);
        model.addAttribute("movie",           movie);
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        return "booking-confirmation";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /bookings/my — Customer: my bookings
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/my")
    public String myBookings(HttpSession session, Model model,
                             RedirectAttributes redirectAttributes) {

        String userId = (String) session.getAttribute("sessionUserId");

        if (userId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please login to view your bookings.");
            return "redirect:/login";
        }

        model.addAttribute("bookings",       bookingService.getBookingsByUserId(userId));
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        model.addAttribute("sessionUserRole", session.getAttribute("sessionUserRole"));
        return "my-bookings";
    }

    // Alias for /bookings/my-bookings (used in templates)
    @GetMapping("/my-bookings")
    public String myBookingsAlias(HttpSession session, Model model,
                                  RedirectAttributes redirectAttributes) {
        return myBookings(session, model, redirectAttributes);
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /bookings/edit/{id} — Show edit form (Admin only)
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/edit/{id}")
    public String showEditBooking(@PathVariable("id") String bookingId,
                                  HttpSession session, Model model,
                                  RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        Booking booking = bookingService.searchBookingById(bookingId);
        if (booking == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Booking not found: " + bookingId);
            return "redirect:/bookings";
        }

        model.addAttribute("booking",         booking);
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        return "edit-booking";
    }

    // ─────────────────────────────────────────────────────────────
    //  POST /bookings/update — Save updated booking (Admin only)
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/update")
    public String updateBooking(@RequestParam String bookingId,
                                @RequestParam String userId,
                                @RequestParam String movieId,
                                @RequestParam String showtimeId,
                                @RequestParam String selectedSeats,
                                @RequestParam int    numberOfTickets,
                                @RequestParam double totalAmount,
                                @RequestParam String status,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        Booking updated = new Booking(bookingId, userId, movieId, showtimeId,
                                      selectedSeats, numberOfTickets, totalAmount, status);

        boolean success = bookingService.updateBooking(updated);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Booking " + bookingId + " updated successfully.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to update booking. Record not found.");
        }

        return "redirect:/bookings";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /bookings/cancel/{id} — Cancel a booking
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/cancel/{id}")
    public String cancelBooking(@PathVariable("id") String bookingId,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {

        String userId = (String) session.getAttribute("sessionUserId");
        if (userId == null) {
            return "redirect:/login";
        }

        // Allow admin or the booking's own user to cancel
        Booking booking = bookingService.searchBookingById(bookingId);
        boolean isOwner = booking != null && booking.getUserId().equals(userId);

        if (!isAdmin(session) && !isOwner) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You can only cancel your own bookings.");
            return "redirect:/bookings/my";
        }

        boolean success = bookingService.cancelBooking(bookingId);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Booking " + bookingId + " has been cancelled.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to cancel booking. Not found or already cancelled.");
        }

        return isAdmin(session) ? "redirect:/bookings" : "redirect:/bookings/my";
    }

    // ─────────────────────────────────────────────────────────────
    //  PRIVATE — Admin check
    // ─────────────────────────────────────────────────────────────
    private boolean isAdmin(HttpSession session) {
        Object role = session.getAttribute("sessionUserRole");
        return "Admin".equalsIgnoreCase(role != null ? role.toString() : "");
    }
}
