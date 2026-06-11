package com.moviesystem.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "movies")
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    private String genre;
    
    private Integer duration; // in minutes

    @Column(nullable = false)
    private Double basePrice; // Base ticket price

    private String posterUrl;
    
    private LocalDate releaseDate;
    
    private String rating; // e.g., "PG-13", "R", "PG"

    @Column(length = 500)
    private String director;

    @Column(length = 500)
    private String cast;

    // Show times stored as comma-separated values
    private String showTimes; // e.g., "10:00,13:00,16:00,19:00"

    @Column(nullable = false)
    private Boolean isActive = true;

    // Constructors
    public Movie() {}

    public Movie(String title, String description, String genre, Integer duration, 
                 Double basePrice, String posterUrl, LocalDate releaseDate, 
                 String rating, String director, String cast, String showTimes) {
        this.title = title;
        this.description = description;
        this.genre = genre;
        this.duration = duration;
        this.basePrice = basePrice;
        this.posterUrl = posterUrl;
        this.releaseDate = releaseDate;
        this.rating = rating;
        this.director = director;
        this.cast = cast;
        this.showTimes = showTimes;
    }

    // Helper method to get show times as list
    public List<String> getShowTimesList() {
        if (showTimes == null || showTimes.isEmpty()) {
            return List.of();
        }
        return List.of(showTimes.split(","));
    }

    // Calculate VIP price (50% higher)
    public Double getVipPrice() {
        return basePrice * 1.5;
    }

    // Calculate regular price
    public Double getRegularPrice() {
        return basePrice;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }

    public Double getBasePrice() { return basePrice; }
    public void setBasePrice(Double basePrice) { this.basePrice = basePrice; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }

    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }

    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }

    public String getCast() { return cast; }
    public void setCast(String cast) { this.cast = cast; }

    public String getShowTimes() { return showTimes; }
    public void setShowTimes(String showTimes) { this.showTimes = showTimes; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
