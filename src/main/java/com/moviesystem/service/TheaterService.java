package com.moviesystem.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.moviesystem.model.Theater;
import com.moviesystem.repository.TheaterRepository;

@Service
public class TheaterService {

    @Autowired
    private TheaterRepository theaterRepository;

    @Lazy
    @Autowired
    private TheaterSeatService theaterSeatService;

    public List<Theater> getAllTheaters() {
        return theaterRepository.findAll();
    }

    public List<Theater> getActiveTheaters() {
        return theaterRepository.findByIsActiveTrue();
    }

    public Optional<Theater> getTheaterById(Long id) {
        return theaterRepository.findById(id);
    }

    public Theater createTheater(Theater theater) {
        // Check if an active theater already exists with this name
        if (theaterRepository.existsActiveByTheaterName(theater.getTheaterName())) {
            throw new RuntimeException("Active theater already exists with name: " + theater.getTheaterName());
        }

        // Set initial current seats to 0 (will be updated when seats are generated)
        theater.setCurrentSeats(0);

        // Ensure new theater is not marked as deleted
        theater.setIsDeleted(false);
        theater.setDeletedAt(null);
        theater.setDeletedReason(null);

        Theater savedTheater = theaterRepository.save(theater);

        // Note: Seat generation will be handled separately via the theater management UI
        // This allows administrators to configure seat layout per theater

        return savedTheater;
    }

    public Theater updateTheater(Long id, Theater updatedTheater) {
        Optional<Theater> existingTheaterOpt = theaterRepository.findById(id);
        if (existingTheaterOpt.isEmpty()) {
            throw new RuntimeException("Theater not found with ID: " + id);
        }

        Theater existingTheater = existingTheaterOpt.get();

        // Update fields (theater name should not be changed after creation to avoid conflicts)
        existingTheater.setDescription(updatedTheater.getDescription());
        existingTheater.setTotalSeats(updatedTheater.getTotalSeats());
        existingTheater.setIsActive(updatedTheater.getIsActive());

        // Update current seats count based on actual seats in database
        long actualCurrentSeats = theaterSeatService.countActiveSeatsByTheaterId(id);
        existingTheater.setCurrentSeats((int) actualCurrentSeats);

        return theaterRepository.save(existingTheater);
    }

    @Transactional
    public void deleteTheater(Long id) {
        Optional<Theater> theaterOpt = theaterRepository.findById(id);
        if (theaterOpt.isEmpty()) {
            throw new RuntimeException("Theater not found with ID: " + id);
        }

        Theater theater = theaterOpt.get();

        try {
            System.out.println("Starting deletion for theater ID: " + id);

            // 1. Hard delete all theater seats in this theater
            System.out.println("Deleting theater seats for theater ID: " + id);
            theaterSeatService.deleteSeatsByTheaterId(id);

            // 2. Hard delete the theater
            theaterRepository.deleteById(id);
            System.out.println("Theater deleted: " + theater.getTheaterName());

        } catch (Exception e) {
            System.err.println("Error during deletion for theater ID " + id + ": " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to delete theater and related records: " + e.getMessage(), e);
        }
    }

    public List<Theater> searchByName(String theaterName) {
        return theaterRepository.findByTheaterNameContainingIgnoreCase(theaterName);
    }

    public long getTotalActiveTheaters() {
        return theaterRepository.countActiveTheaters();
    }

    public Long getTotalCapacity() {
        return theaterRepository.getTotalCapacityOfActiveTheaters();
    }

    /**
     * Get theater statistics including seat counts
     */
    public TheaterStatistics getTheaterStatistics(Long theaterId) {
        Theater theater = theaterRepository.findById(theaterId)
                .orElseThrow(() -> new RuntimeException("Theater not found"));

        long totalSeats = theaterSeatService.countSeatsByTheaterId(theaterId);
        long availableSeats = theaterSeatService.countAvailableSeatsByTheaterId(theaterId);
        long occupiedSeats = theaterSeatService.countSeatsByTheaterIdAndStatus(theaterId,
                com.moviesystem.model.TheaterSeat.SeatStatus.OCCUPIED);
        long reservedSeats = theaterSeatService.countSeatsByTheaterIdAndStatus(theaterId,
                com.moviesystem.model.TheaterSeat.SeatStatus.RESERVED);

        long vipSeats = theaterSeatService.countSeatsByTheaterIdAndSection(theaterId,
                com.moviesystem.model.TheaterSeat.SeatSection.VIP);
        long sectionASeats = theaterSeatService.countSeatsByTheaterIdAndSection(theaterId,
                com.moviesystem.model.TheaterSeat.SeatSection.SECTION_A);
        long sectionBSeats = theaterSeatService.countSeatsByTheaterIdAndSection(theaterId,
                com.moviesystem.model.TheaterSeat.SeatSection.SECTION_B);

        return new TheaterStatistics(totalSeats, availableSeats, occupiedSeats, reservedSeats,
                vipSeats, sectionASeats, sectionBSeats);
    }

    /**
     * Statistics class for theater data
     */
    public static class TheaterStatistics {
        private final long totalSeats;
        private final long availableSeats;
        private final long occupiedSeats;
        private final long reservedSeats;
        private final long vipSeats;
        private final long sectionASeats;
        private final long sectionBSeats;

        public TheaterStatistics(long totalSeats, long availableSeats, long occupiedSeats,
                long reservedSeats, long vipSeats, long sectionASeats, long sectionBSeats) {
            this.totalSeats = totalSeats;
            this.availableSeats = availableSeats;
            this.occupiedSeats = occupiedSeats;
            this.reservedSeats = reservedSeats;
            this.vipSeats = vipSeats;
            this.sectionASeats = sectionASeats;
            this.sectionBSeats = sectionBSeats;
        }

        // Getters
        public long getTotalSeats() { return totalSeats; }
        public long getAvailableSeats() { return availableSeats; }
        public long getOccupiedSeats() { return occupiedSeats; }
        public long getReservedSeats() { return reservedSeats; }
        public long getVipSeats() { return vipSeats; }
        public long getSectionASeats() { return sectionASeats; }
        public long getSectionBSeats() { return sectionBSeats; }
    }
}