package com.moviebooking.controller;

import com.moviebooking.model.Booking;
import com.moviebooking.model.Movie;
import com.moviebooking.model.Payment;
import com.moviebooking.model.Showtime;
import com.moviebooking.service.BookingService;
import com.moviebooking.service.MovieService;
import com.moviebooking.service.PaymentService;
import com.moviebooking.service.ShowtimeService;
import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/**
 * PaymentController — Handles all HTTP requests for Payment Management (Component 05).
 *
 * Routes:
 *   GET  /payments                         → Admin: list all payments
 *   GET  /payments/create/{bookingId}      → Show payment form
 *   GET  /payment/new                      → Alias (from booking-confirmation.html)
 *   POST /payments/create                  → Process payment (simulated)
 *   GET  /payments/success/{paymentId}     → Payment success page
 *   GET  /payments/ticket/{paymentId}      → Print ticket view
 *   GET  /payments/update/{id}             → Show status update form (Admin)
 *   POST /payments/update                  → Save status update (Admin)
 *   GET  /payments/delete/{id}             → Delete payment (Admin)
 */
@Controller
public class PaymentController {

    private final PaymentService  paymentService  = new PaymentService();
    private final BookingService  bookingService  = new BookingService();
    private final ShowtimeService showtimeService = new ShowtimeService();
    private final MovieService    movieService    = new MovieService();

    // ─────────────────────────────────────────────────────────────
    //  GET /payment/new — Alias from booking-confirmation.html
    //  Accepts: ?bookingId=BK001&amount=1600.0
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/payment/new")
    public String paymentNewAlias(@RequestParam(required = false) String bookingId,
                                  RedirectAttributes redirectAttributes) {
        if (bookingId != null && !bookingId.isBlank()) {
            return "redirect:/payments/create/" + bookingId;
        }
        redirectAttributes.addFlashAttribute("errorMessage", "Booking ID missing.");
        return "redirect:/bookings/my";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /payments/create/{bookingId} — Show the payment form
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/payments/create/{bookingId}")
    public String showPaymentForm(@PathVariable("bookingId") String bookingId,
                                  HttpSession session, Model model,
                                  RedirectAttributes redirectAttributes) {

        if (session.getAttribute("sessionUserId") == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please login to make a payment.");
            return "redirect:/login";
        }

        Booking booking = bookingService.searchBookingById(bookingId);
        if (booking == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Booking not found: " + bookingId);
            return "redirect:/bookings/my";
        }

        // Check if already paid
        Payment existingPayment = paymentService.getPaymentByBookingId(bookingId);
        if (existingPayment != null && "Completed".equalsIgnoreCase(existingPayment.getPaymentStatus())) {
            return "redirect:/payments/success/" + existingPayment.getPaymentId();
        }

        Showtime showtime = showtimeService.searchShowtimeById(booking.getShowtimeId());
        Movie    movie    = movieService.searchMovieById(booking.getMovieId());

        model.addAttribute("booking",         booking);
        model.addAttribute("showtime",        showtime);
        model.addAttribute("movie",           movie);
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        return "payment";
    }

    // ─────────────────────────────────────────────────────────────
    //  POST /payments/create — Process simulated payment
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/payments/create")
    public String processPayment(@RequestParam String bookingId,
                                 @RequestParam double amount,
                                 @RequestParam String paymentMethod,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        if (session.getAttribute("sessionUserId") == null) {
            return "redirect:/login";
        }

        // Generate payment ID
        String paymentId = paymentService.generatePaymentId();

        // Build Payment object — status is "Completed" (simulated success)
        Payment payment = new Payment();
        payment.setPaymentId(paymentId);
        payment.setBookingId(bookingId);
        payment.setAmount(amount);
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentStatus("Completed");

        // Try to set date via reflection (if field exists in model)
        try {
            java.lang.reflect.Method m = payment.getClass().getMethod("setPaymentDate", String.class);
            m.invoke(payment, LocalDate.now().toString());
        } catch (Exception ignored) {}

        boolean success = paymentService.createPayment(payment);

        if (success) {
            // Optionally mark booking as paid/confirmed — already Confirmed by default
            return "redirect:/payments/success/" + paymentId;
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Payment processing failed. Please try again.");
            return "redirect:/payments/create/" + bookingId;
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /payments/success/{paymentId} — Payment success page
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/payments/success/{paymentId}")
    public String paymentSuccess(@PathVariable("paymentId") String paymentId,
                                 HttpSession session, Model model,
                                 RedirectAttributes redirectAttributes) {

        Payment payment = paymentService.searchPaymentById(paymentId);
        if (payment == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Payment not found: " + paymentId);
            return "redirect:/bookings/my";
        }

        Booking  booking  = bookingService.searchBookingById(payment.getBookingId());
        Showtime showtime = booking != null ? showtimeService.searchShowtimeById(booking.getShowtimeId()) : null;
        Movie    movie    = booking != null ? movieService.searchMovieById(booking.getMovieId()) : null;

        model.addAttribute("payment",         payment);
        model.addAttribute("booking",         booking);
        model.addAttribute("showtime",        showtime);
        model.addAttribute("movie",           movie);
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        return "payment-success";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /payments/ticket/{paymentId} — Printable ticket
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/payments/ticket/{paymentId}")
    public String showTicket(@PathVariable("paymentId") String paymentId,
                             HttpSession session, Model model,
                             RedirectAttributes redirectAttributes) {

        Payment payment = paymentService.searchPaymentById(paymentId);
        if (payment == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Payment not found.");
            return "redirect:/bookings/my";
        }

        Booking  booking  = bookingService.searchBookingById(payment.getBookingId());
        Showtime showtime = booking != null ? showtimeService.searchShowtimeById(booking.getShowtimeId()) : null;
        Movie    movie    = booking != null ? movieService.searchMovieById(booking.getMovieId()) : null;

        model.addAttribute("payment",         payment);
        model.addAttribute("booking",         booking);
        model.addAttribute("showtime",        showtime);
        model.addAttribute("movie",           movie);
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        return "ticket";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /payments — Admin: list all payments
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/payments")
    public String listPayments(HttpSession session, Model model,
                               RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied. Admin login required.");
            return "redirect:/login";
        }

        List<Payment> payments = paymentService.getAllPayments();
        model.addAttribute("payments",        payments);
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        model.addAttribute("sessionUserRole", session.getAttribute("sessionUserRole"));
        return "payment-list";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /payments/update/{id} — Show status update form (Admin)
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/payments/update/{id}")
    public String showUpdateForm(@PathVariable("id") String paymentId,
                                 HttpSession session, Model model,
                                 RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        Payment payment = paymentService.searchPaymentById(paymentId);
        if (payment == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Payment not found: " + paymentId);
            return "redirect:/payments";
        }

        model.addAttribute("payment",         payment);
        model.addAttribute("sessionUserName", session.getAttribute("sessionUserName"));
        return "payment-list";    // Handled inline via modal / redirect on the list page
    }

    // ─────────────────────────────────────────────────────────────
    //  POST /payments/update — Save status update (Admin)
    // ─────────────────────────────────────────────────────────────
    @PostMapping("/payments/update")
    public String updatePaymentStatus(@RequestParam String paymentId,
                                      @RequestParam String paymentStatus,
                                      HttpSession session,
                                      RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        boolean success = paymentService.updatePaymentStatus(paymentId, paymentStatus);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Payment " + paymentId + " status updated to: " + paymentStatus);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Failed to update payment. Record not found.");
        }

        return "redirect:/payments";
    }

    // ─────────────────────────────────────────────────────────────
    //  GET /payments/delete/{id} — Delete a payment (Admin)
    // ─────────────────────────────────────────────────────────────
    @GetMapping("/payments/delete/{id}")
    public String deletePayment(@PathVariable("id") String paymentId,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {

        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Access denied.");
            return "redirect:/login";
        }

        boolean success = paymentService.deletePayment(paymentId);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Payment " + paymentId + " deleted.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Payment not found: " + paymentId);
        }

        return "redirect:/payments";
    }

    // ─────────────────────────────────────────────────────────────
    //  PRIVATE — Admin check
    // ─────────────────────────────────────────────────────────────
    private boolean isAdmin(HttpSession session) {
        Object role = session.getAttribute("sessionUserRole");
        return "Admin".equalsIgnoreCase(role != null ? role.toString() : "");
    }
}
