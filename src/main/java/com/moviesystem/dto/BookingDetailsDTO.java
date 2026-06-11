package com.moviesystem.dto;

import com.moviesystem.model.MovieBooking;
import java.time.LocalDateTime;

public class BookingDetailsDTO {
    private Long id;
    private String bookingReference;
    private String movieTitle;
    private Long movieId;
    private String theaterName;
    private Long theaterId;
    private String showtime;
    private String seatIds;
    private Integer totalSeats;
    private Integer vipSeats;
    private Integer regularSeats;
    private Double totalPrice;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private LocalDateTime confirmedAt;
    private Long userId;

    // Constructor from MovieBooking entity
    public BookingDetailsDTO(MovieBooking booking) {
        this.id = booking.getId();
        this.bookingReference = booking.getBookingReference();
        this.movieTitle = booking.getMovie() != null ? booking.getMovie().getTitle() : null;
        this.movieId = booking.getMovie() != null ? booking.getMovie().getId() : null;
        this.theaterName = booking.getTheater() != null ? booking.getTheater().getTheaterName() : null;
        this.theaterId = booking.getTheater() != null ? booking.getTheater().getId() : null;
        this.showtime = booking.getShowtime();
        this.seatIds = booking.getSeatIds();
        this.totalSeats = booking.getTotalSeats();
        this.vipSeats = booking.getVipSeats();
        this.regularSeats = booking.getRegularSeats();
        this.totalPrice = booking.getTotalPrice();
        this.status = booking.getStatus().name();
        this.createdAt = booking.getCreatedAt();
        this.expiresAt = booking.getExpiresAt();
        this.confirmedAt = booking.getConfirmedAt();
        this.userId = booking.getUser() != null ? booking.getUser().getId() : null;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBookingReference() {
        return bookingReference;
    }

    public void setBookingReference(String bookingReference) {
        this.bookingReference = bookingReference;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public Long getMovieId() {
        return movieId;
    }

    public void setMovieId(Long movieId) {
        this.movieId = movieId;
    }

    public String getTheaterName() {
        return theaterName;
    }

    public void setTheaterName(String theaterName) {
        this.theaterName = theaterName;
    }

    public Long getTheaterId() {
        return theaterId;
    }

    public void setTheaterId(Long theaterId) {
        this.theaterId = theaterId;
    }

    public String getShowtime() {
        return showtime;
    }

    public void setShowtime(String showtime) {
        this.showtime = showtime;
    }

    public String getSeatIds() {
        return seatIds;
    }

    public void setSeatIds(String seatIds) {
        this.seatIds = seatIds;
    }

    public Integer getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(Integer totalSeats) {
        this.totalSeats = totalSeats;
    }

    public Integer getVipSeats() {
        return vipSeats;
    }

    public void setVipSeats(Integer vipSeats) {
        this.vipSeats = vipSeats;
    }

    public Integer getRegularSeats() {
        return regularSeats;
    }

    public void setRegularSeats(Integer regularSeats) {
        this.regularSeats = regularSeats;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public void setConfirmedAt(LocalDateTime confirmedAt) {
        this.confirmedAt = confirmedAt;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
