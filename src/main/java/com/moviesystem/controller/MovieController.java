package com.moviesystem.controller;

import com.moviesystem.dto.BookingDetailsDTO;
import com.moviesystem.model.Movie;
import com.moviesystem.model.MovieBooking;
import com.moviesystem.model.Theater;
import com.moviesystem.model.TheaterSeat;
import com.moviesystem.service.MovieBookingService;
import com.moviesystem.service.MovieService;
import com.moviesystem.service.TheaterService;
import com.moviesystem.service.TheaterSeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/client/movies")
public class MovieController {

    @Autowired
    private MovieService movieService;

    @Autowired
    private TheaterService theaterService;

    @Autowired
    private TheaterSeatService theaterSeatService;

    @Autowired
    private MovieBookingService bookingService;

    // Display movies browsing page
    @GetMapping
    public String showMoviesPage(Model model) {
        return "client/movies";
    }

    // Display seat selection page
    @GetMapping("/select-seats")
    public String showSeatSelectionPage(
            @RequestParam Long movieId,
            @RequestParam String showtime,
            @RequestParam(required = false) String date,
            HttpSession session,
            Model model) {
        
        // Get movie details
        Movie movie = movieService.getMovieById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie not found"));
        
        // Use current date if date not provided
        String bookingDate = date != null ? date : java.time.LocalDate.now().toString();
        
        model.addAttribute("movie", movie);
        model.addAttribute("showtime", showtime);
        model.addAttribute("selectedDate", bookingDate);
        model.addAttribute("bookingDate", bookingDate);
        
        return "client/select-seats";
    }

    // Display payment page
    @GetMapping("/payment")
    public String showPaymentPage(
            @RequestParam String reference,
            HttpSession session,
            Model model) {
        
        model.addAttribute("bookingReference", reference);
        return "client/payment";
    }

    // Display booking success page
    @GetMapping("/booking-success")
    public String showBookingSuccessPage(
            @RequestParam String reference,
            Model model) {
        
        model.addAttribute("bookingReference", reference);
        return "client/booking-success";
    }

    // Display bookings page
    @GetMapping("/bookings")
    public String showBookingsPage() {
        return "client/bookings";
    }

    // Display profile page
    @GetMapping("/profile")
    public String showProfilePage() {
        return "client/profile";
    }

    // API: Get all active movies
    @GetMapping("/api/all")
    @ResponseBody
    public ResponseEntity<List<Movie>> getAllMovies() {
        List<Movie> movies = movieService.getAllActiveMovies();
        return ResponseEntity.ok(movies);
    }

    // API: Get movie by ID
    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Movie> getMovieById(@PathVariable Long id) {
        return movieService.getMovieById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // API: Get movies by genre
    @GetMapping("/api/genre/{genre}")
    @ResponseBody
    public ResponseEntity<List<Movie>> getMoviesByGenre(@PathVariable String genre) {
        List<Movie> movies = movieService.getMoviesByGenre(genre);
        return ResponseEntity.ok(movies);
    }

    // API: Get all active theaters
    @GetMapping("/api/theaters")
    @ResponseBody
    public ResponseEntity<List<Theater>> getAllTheaters() {
        List<Theater> theaters = theaterService.getActiveTheaters();
        return ResponseEntity.ok(theaters);
    }

    // API: Get seats for a specific theater with booking information
    @GetMapping("/api/theaters/{theaterId}/seats")
    @ResponseBody
    public ResponseEntity<List<TheaterSeat>> getTheaterSeats(
            @PathVariable Long theaterId,
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) String showtime,
            @RequestParam(required = false) String date) {
        
        List<TheaterSeat> seats = theaterSeatService.getSeatsByTheaterId(theaterId);
        
        // If movie, showtime, and date are provided, check for existing bookings
        if (movieId != null && showtime != null && date != null) {
            seats = bookingService.getSeatsWithBookingStatus(seats, movieId, showtime, date);
        }
        
        return ResponseEntity.ok(seats);
    }

    // API: Create pending booking (blocks seats for 5 minutes)
    @PostMapping("/api/bookings")
    @ResponseBody
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest request, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.status(401).body(Map.of("error", "User not logged in"));
            }

            MovieBooking booking = bookingService.createPendingBooking(
                    userId,
                    request.getMovieId(),
                    request.getTheaterId(),
                    request.getShowtime(),
                    request.getDate(),
                    request.getSeatIds()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("bookingReference", booking.getBookingReference());
            response.put("totalPrice", booking.getTotalPrice());
            response.put("expiresAt", booking.getExpiresAt());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // API: Confirm booking (after payment)
    @PostMapping("/api/bookings/{reference}/confirm")
    @ResponseBody
    public ResponseEntity<?> confirmBooking(@PathVariable String reference) {
        try {
            MovieBooking booking = bookingService.confirmBooking(reference);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Booking confirmed successfully",
                    "bookingReference", booking.getBookingReference()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // API: Cancel booking
    @PostMapping("/api/bookings/{reference}/cancel")
    @ResponseBody
    public ResponseEntity<?> cancelBooking(@PathVariable String reference) {
        try {
            bookingService.cancelBooking(reference);
            return ResponseEntity.ok(Map.of("success", true, "message", "Booking cancelled"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // API: Get user's bookings
    @GetMapping("/api/my-bookings")
    @ResponseBody
    public ResponseEntity<?> getMyBookings(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "User not logged in"));
        }

        List<MovieBooking> bookings = bookingService.getUserBookings(userId);
        List<BookingDetailsDTO> bookingDTOs = bookings.stream()
                .map(BookingDetailsDTO::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(bookingDTOs);
    }

    // API: Get booking details by reference
    @GetMapping("/api/bookings/{reference}")
    @ResponseBody
    public ResponseEntity<?> getBookingDetails(@PathVariable String reference) {
        return bookingService.getBookingByReference(reference)
                .map(booking -> ResponseEntity.ok((Object) new BookingDetailsDTO(booking)))
                .orElse(ResponseEntity.notFound().build());
    }

    // Booking request DTO
    public static class BookingRequest {
        private Long movieId;
        private Long theaterId;
        private String showtime;
        private String date;
        private List<Long> seatIds;

        public Long getMovieId() { return movieId; }
        public void setMovieId(Long movieId) { this.movieId = movieId; }

        public Long getTheaterId() { return theaterId; }
        public void setTheaterId(Long theaterId) { this.theaterId = theaterId; }

        public String getShowtime() { return showtime; }
        public void setShowtime(String showtime) { this.showtime = showtime; }

        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }

        public List<Long> getSeatIds() { return seatIds; }
        public void setSeatIds(List<Long> seatIds) { this.seatIds = seatIds; }
    }
}

// Separate controller for direct /client routes (to handle /client/bookings)
@Controller
@RequestMapping("/client")
class ClientViewController {
    
    @GetMapping("/bookings")
    public String showBookingsPage() {
        return "client/bookings";
    }
}
