package com.moviesystem.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.moviesystem.model.TheaterSeat;
import com.moviesystem.model.TheaterSeat.SeatSection;
import com.moviesystem.model.TheaterSeat.SeatStatus;

@Repository
public interface TheaterSeatRepository extends JpaRepository<TheaterSeat, Long> {

    List<TheaterSeat> findByTheaterId(Long theaterId);

    List<TheaterSeat> findByTheaterIdAndSeatSection(Long theaterId, SeatSection section);

    List<TheaterSeat> findBySeatStatus(SeatStatus status);

    Optional<TheaterSeat> findBySeatNumber(String seatNumber);

    @Query("SELECT COUNT(s) FROM TheaterSeat s WHERE s.theater.id = :theaterId")
    long countByTheaterId(@Param("theaterId") Long theaterId);

    @Query("SELECT COUNT(s) FROM TheaterSeat s WHERE s.theater.id = :theaterId AND s.seatSection = :section")
    long countByTheaterIdAndSection(@Param("theaterId") Long theaterId, @Param("section") SeatSection section);

    @Query("SELECT COUNT(s) FROM TheaterSeat s WHERE s.theater.id = :theaterId AND s.seatStatus = :status")
    long countByTheaterIdAndStatus(@Param("theaterId") Long theaterId, @Param("status") SeatStatus status);

    @Query("SELECT s FROM TheaterSeat s WHERE s.theater.id = :theaterId ORDER BY s.seatSection, s.rowNumber, s.columnNumber")
    List<TheaterSeat> findByTheaterIdOrderBySectionAndPosition(@Param("theaterId") Long theaterId);

    boolean existsBySeatNumber(String seatNumber);

    void deleteByTheaterId(Long theaterId);

    // Find available seats in a theater
    @Query("SELECT s FROM TheaterSeat s WHERE s.theater.id = :theaterId AND s.seatStatus = 'AVAILABLE' AND s.isActive = true AND (s.isDeleted IS NULL OR s.isDeleted = false)")
    List<TheaterSeat> findAvailableSeatsByTheaterId(@Param("theaterId") Long theaterId);

    // Count available seats by theater
    @Query("SELECT COUNT(s) FROM TheaterSeat s WHERE s.theater.id = :theaterId AND s.seatStatus = 'AVAILABLE' AND s.isActive = true AND (s.isDeleted IS NULL OR s.isDeleted = false)")
    long countAvailableSeatsByTheaterId(@Param("theaterId") Long theaterId);

    // Find seats by section and status
    @Query("SELECT s FROM TheaterSeat s WHERE s.theater.id = :theaterId AND s.seatSection = :section AND s.seatStatus = :status")
    List<TheaterSeat> findByTheaterIdAndSectionAndStatus(@Param("theaterId") Long theaterId,
                                                       @Param("section") SeatSection section,
                                                       @Param("status") SeatStatus status);

    // Count available seats by section
    @Query("SELECT COUNT(s) FROM TheaterSeat s WHERE s.theater.id = :theaterId AND s.seatSection = :section AND s.seatStatus = 'AVAILABLE' AND s.isActive = true AND (s.isDeleted IS NULL OR s.isDeleted = false)")
    long countAvailableSeatsByTheaterIdAndSection(@Param("theaterId") Long theaterId, @Param("section") SeatSection section);
}