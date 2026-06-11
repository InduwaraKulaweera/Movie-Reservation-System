package com.moviesystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.moviesystem.model.Theater;

@Repository
public interface TheaterRepository extends JpaRepository<Theater, Long> {

    // Find only active theaters
    List<Theater> findByIsActiveTrue();

    // Find all theaters (including inactive ones) - for admin management
    List<Theater> findAll();

    // Custom query to check if theater name exists
    @Query("SELECT COUNT(t) FROM Theater t WHERE t.theaterName = :theaterName AND t.id != :excludeId")
    int countByTheaterNameExcludingId(@Param("theaterName") String theaterName,
                                    @Param("excludeId") Long excludeId);

    // Find theaters by name containing (case insensitive)
    List<Theater> findByTheaterNameContainingIgnoreCase(String theaterName);

    // Check if active theater exists with given name
    @Query("SELECT COUNT(t) > 0 FROM Theater t WHERE t.theaterName = :theaterName AND (t.isDeleted IS NULL OR t.isDeleted = false)")
    boolean existsActiveByTheaterName(@Param("theaterName") String theaterName);

    @Query("SELECT t FROM Theater t WHERE t.theaterName = :theaterName")
    List<Theater> findByTheaterName(@Param("theaterName") String theaterName);

    @Query("SELECT COUNT(t) FROM Theater t")
    long countActiveTheaters();

    @Query("SELECT COALESCE(SUM(t.totalSeats), 0) FROM Theater t WHERE t.isActive = true AND (t.isDeleted IS NULL OR t.isDeleted = false)")
    Long getTotalCapacityOfActiveTheaters();
}