package com.moviesystem.repository;

import com.moviesystem.model.MovieBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MovieBookingRepository extends JpaRepository<MovieBooking, Long> {

    Optional<MovieBooking> findByBookingReference(String bookingReference);

    List<MovieBooking> findByUserId(Long userId);

    @Query("SELECT mb FROM MovieBooking mb WHERE mb.status = 'PENDING' AND mb.expiresAt < :now")
    List<MovieBooking> findExpiredPendingBookings(@Param("now") LocalDateTime now);

    @Query("SELECT mb FROM MovieBooking mb WHERE mb.theater.id = :theaterId AND mb.showtime = :showtime AND mb.status IN ('PENDING', 'CONFIRMED')")
    List<MovieBooking> findActiveBookingsByTheaterAndShowtime(@Param("theaterId") Long theaterId, @Param("showtime") String showtime);

    @Query("SELECT mb FROM MovieBooking mb WHERE mb.movie.id = :movieId AND mb.showtime = :showtime AND mb.bookingDate = :date AND mb.status IN ('PENDING', 'CONFIRMED')")
    List<MovieBooking> findActiveBookingsByMovieShowtimeAndDate(@Param("movieId") Long movieId, @Param("showtime") String showtime, @Param("date") String date);
}
