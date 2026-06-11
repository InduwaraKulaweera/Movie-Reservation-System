package com.moviesystem.service;

import com.moviesystem.model.*;
import com.moviesystem.repository.MovieBookingRepository;
import com.moviesystem.repository.TheaterSeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MovieBookingService {

    @Autowired
    private MovieBookingRepository bookingRepository;

    @Autowired
    private TheaterSeatService seatService;

    @Autowired
    private TheaterSeatRepository seatRepository;

    @Autowired
    private MovieService movieService;

    @Autowired
    private TheaterService theaterService;

    @Autowired
    private UserService userService;

    /**
     * Create a pending booking and block seats for 5 minutes
     */
    @Transactional
    public MovieBooking createPendingBooking(Long userId, Long movieId, Long theaterId, String showtime, String bookingDate, List<Long> seatIds) {
        System.out.println("🎫 Creating pending booking for user: " + userId);
        System.out.println("📍 Movie: " + movieId + ", Theater: " + theaterId + ", Showtime: " + showtime);
        System.out.println("💺 Seat IDs: " + seatIds);

        // Validate entities exist
        User user = userService.getUserById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Movie movie = movieService.getMovieById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie not found"));
        Theater theater = theaterService.getTheaterById(theaterId)
                .orElseThrow(() -> new RuntimeException("Theater not found"));

        // Get all seats
        List<TheaterSeat> seats = new ArrayList<>();
        for (Long seatId : seatIds) {
            TheaterSeat seat = seatService.getSeatById(seatId)
                    .orElseThrow(() -> new RuntimeException("Seat not found: " + seatId));
            
            // Check if seat is available
            if (seat.getSeatStatus() != TheaterSeat.SeatStatus.AVAILABLE) {
                throw new RuntimeException("Seat " + seat.getSeatNumber() + " is not available");
            }
            seats.add(seat);
        }

        // Calculate pricing
        int vipSeats = 0;
        int regularSeats = 0;
        double totalPrice = 0.0;

        for (TheaterSeat seat : seats) {
            if (seat.getSeatSection() == TheaterSeat.SeatSection.VIP) {
                vipSeats++;
                totalPrice += movie.getVipPrice();
            } else {
                regularSeats++;
                totalPrice += movie.getRegularPrice();
            }
        }

        System.out.println("💰 Pricing - VIP seats: " + vipSeats + ", Regular seats: " + regularSeats + ", Total: $" + totalPrice);

        // Create booking
        MovieBooking booking = new MovieBooking();
        booking.setUser(user);
        booking.setMovie(movie);
        booking.setTheater(theater);
        booking.setShowtime(showtime);
        booking.setBookingDate(bookingDate);
        booking.setSeatIds(seatIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
        booking.setTotalSeats(seatIds.size());
        booking.setVipSeats(vipSeats);
        booking.setRegularSeats(regularSeats);
        booking.setTotalPrice(totalPrice);
        booking.setStatus(MovieBooking.BookingStatus.PENDING);
        booking.setBookingReference(generateBookingReference());
        booking.setCreatedAt(LocalDateTime.now());
        booking.setExpiresAt(LocalDateTime.now().plusMinutes(5)); // 5-minute timeout

        // Save booking
        MovieBooking savedBooking = bookingRepository.save(booking);
        System.out.println("✅ Booking created with reference: " + savedBooking.getBookingReference());

        // Block all seats
        for (TheaterSeat seat : seats) {
            seat.setSeatStatus(TheaterSeat.SeatStatus.RESERVED);
            seatRepository.save(seat);
        }
        System.out.println("🔒 " + seats.size() + " seats blocked (status: RESERVED)");

        return savedBooking;
    }

    /**
     * Confirm booking after payment
     */
    @Transactional
    public MovieBooking confirmBooking(String bookingReference) {
        System.out.println("✅ Confirming booking: " + bookingReference);

        MovieBooking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getStatus() != MovieBooking.BookingStatus.PENDING) {
            throw new RuntimeException("Booking is not pending");
        }

        if (booking.isExpired()) {
            throw new RuntimeException("Booking has expired");
        }

        // Update booking status
        booking.setStatus(MovieBooking.BookingStatus.CONFIRMED);
        booking.setConfirmedAt(LocalDateTime.now());
        MovieBooking confirmedBooking = bookingRepository.save(booking);

        // Update seats to OCCUPIED
        List<Long> seatIds = Arrays.stream(booking.getSeatIds().split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());

        for (Long seatId : seatIds) {
            seatService.getSeatById(seatId).ifPresent(seat -> {
                seat.setSeatStatus(TheaterSeat.SeatStatus.OCCUPIED);
                seatRepository.save(seat);
            });
        }

        System.out.println("🎉 Booking confirmed! Seats now OCCUPIED");
        return confirmedBooking;
    }

    /**
     * Cancel booking and release seats
     */
    @Transactional
    public void cancelBooking(String bookingReference) {
        System.out.println("❌ Cancelling booking: " + bookingReference);

        MovieBooking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        booking.setStatus(MovieBooking.BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        // Release seats
        releaseSeatsForBooking(booking);
    }

    /**
     * Scheduled job to clean up expired bookings (runs every minute)
     */
    @Scheduled(fixedRate = 60000) // Every 60 seconds
    @Transactional
    public void cleanupExpiredBookings() {
        LocalDateTime now = LocalDateTime.now();
        List<MovieBooking> expiredBookings = bookingRepository.findExpiredPendingBookings(now);

        if (!expiredBookings.isEmpty()) {
            System.out.println("🧹 Cleanup job - Found " + expiredBookings.size() + " expired bookings");

            for (MovieBooking booking : expiredBookings) {
                System.out.println("⏰ Expiring booking: " + booking.getBookingReference());
                booking.setStatus(MovieBooking.BookingStatus.EXPIRED);
                bookingRepository.save(booking);

                // Release seats
                releaseSeatsForBooking(booking);
            }

            System.out.println("✅ Cleanup complete - Released seats for " + expiredBookings.size() + " expired bookings");
        }
    }

    /**
     * Release seats for a booking
     */
    private void releaseSeatsForBooking(MovieBooking booking) {
        List<Long> seatIds = Arrays.stream(booking.getSeatIds().split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());

        for (Long seatId : seatIds) {
            seatService.getSeatById(seatId).ifPresent(seat -> {
                if (seat.getSeatStatus() == TheaterSeat.SeatStatus.RESERVED) {
                    seat.setSeatStatus(TheaterSeat.SeatStatus.AVAILABLE);
                    seatRepository.save(seat);
                }
            });
        }

        System.out.println("🔓 Released " + seatIds.size() + " seats (status: AVAILABLE)");
    }

    /**
     * Get seats with booking status for a specific movie, date, and showtime
     */
    public List<TheaterSeat> getSeatsWithBookingStatus(List<TheaterSeat> seats, Long movieId, String showtime, String date) {
        // Get all active bookings for this specific movie, showtime, and date
        List<MovieBooking> activeBookings = bookingRepository
                .findActiveBookingsByMovieShowtimeAndDate(movieId, showtime, date);

        Set<Long> blockedSeatIds = new HashSet<>();
        for (MovieBooking booking : activeBookings) {
            // Skip expired pending bookings
            if (booking.getStatus() == MovieBooking.BookingStatus.PENDING && booking.isExpired()) {
                continue;
            }
            
            // Add seat IDs to blocked set
            List<Long> seatIds = Arrays.stream(booking.getSeatIds().split(","))
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            blockedSeatIds.addAll(seatIds);
        }

        // Update seat status based on booking status
        for (TheaterSeat seat : seats) {
            if (blockedSeatIds.contains(seat.getId())) {
                seat.setSeatStatus(TheaterSeat.SeatStatus.OCCUPIED);
            } else {
                seat.setSeatStatus(TheaterSeat.SeatStatus.AVAILABLE);
            }
        }

        return seats;
    }

    /**
     * Get blocked seat IDs for a specific theater and showtime
     */
    public Set<Long> getBlockedSeatIds(Long theaterId, String showtime) {
        List<MovieBooking> activeBookings = bookingRepository
                .findActiveBookingsByTheaterAndShowtime(theaterId, showtime);

        Set<Long> blockedSeatIds = new HashSet<>();
        for (MovieBooking booking : activeBookings) {
            if (booking.getStatus() == MovieBooking.BookingStatus.PENDING && booking.isExpired()) {
                continue; // Skip expired bookings
            }
            List<Long> seatIds = Arrays.stream(booking.getSeatIds().split(","))
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
            blockedSeatIds.addAll(seatIds);
        }

        return blockedSeatIds;
    }

    /**
     * Get user's bookings
     */
    public List<MovieBooking> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    /**
     * Get booking by reference
     */
    public Optional<MovieBooking> getBookingByReference(String reference) {
        return bookingRepository.findByBookingReference(reference);
    }

    /**
     * Get booking by ID
     */
    public MovieBooking getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + bookingId));
    }

    /**
     * Generate unique booking reference
     */
    private String generateBookingReference() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", new Random().nextInt(10000));
        return "MB" + timestamp + random;
    }
}
