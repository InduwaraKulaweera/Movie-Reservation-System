package com.moviesystem.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.moviesystem.model.Theater;
import com.moviesystem.model.TheaterSeat;
import com.moviesystem.model.TheaterSeat.SeatSection;
import com.moviesystem.model.TheaterSeat.SeatStatus;
import com.moviesystem.repository.TheaterSeatRepository;

@Service
@Transactional
public class TheaterSeatService {

    @Autowired
    private TheaterSeatRepository theaterSeatRepository;

    @Lazy
    @Autowired
    private TheaterService theaterService;

    public List<TheaterSeat> getAllSeats() {
        return theaterSeatRepository.findAll();
    }

    public List<TheaterSeat> getSeatsByTheaterId(Long theaterId) {
        try {
            System.out.println("SERVICE: getSeatsByTheaterId() called with theaterId: " + theaterId);

            if (theaterId == null) {
                System.err.println("SERVICE: theaterId is null");
                return List.of();
            }

            System.out.println("SERVICE: Calling repository.findByTheaterId(" + theaterId + ")");
            List<TheaterSeat> seats = theaterSeatRepository.findByTheaterId(theaterId);

            System.out.println("SERVICE: Repository returned " + (seats != null ? seats.size() : "null") + " seats");

            if (seats != null && !seats.isEmpty()) {
                System.out.println("SERVICE: First seat details - ID: " + seats.get(0).getId()
                        + ", Number: " + seats.get(0).getSeatNumber()
                        + ", Section: " + seats.get(0).getSeatSection());
            }

            return seats != null ? seats : List.of();

        } catch (Exception e) {
            System.err.println("SERVICE: Error in getSeatsByTheaterId: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

    public Optional<TheaterSeat> getSeatById(Long seatId) {
        return theaterSeatRepository.findById(seatId);
    }

    /**
     * Automatically generate seats for a specific section in a theater
     * This follows the layout: VIP at top, Section A (right), Section B (left)
     */
    public List<TheaterSeat> generateSeatsForSection(Long theaterId, SeatSection section, int numberOfSeats, int seatsPerRow) {
        // Validate theater exists
        Theater theater = theaterService.getTheaterById(theaterId)
                .orElseThrow(() -> new RuntimeException("Theater not found"));

        // Check capacity constraint
        long existingSeats = theaterSeatRepository.countByTheaterId(theaterId);
        if (existingSeats + numberOfSeats > theater.getTotalSeats()) {
            throw new RuntimeException(
                    "Cannot generate " + numberOfSeats + " seats. "
                    + "Theater capacity: " + theater.getTotalSeats() + ", "
                    + "Existing seats: " + existingSeats + ", "
                    + "Available capacity: " + (theater.getTotalSeats() - existingSeats)
            );
        }

        List<TheaterSeat> generatedSeats = new ArrayList<>();

        // Calculate rows and columns
        int totalRows = (int) Math.ceil((double) numberOfSeats / seatsPerRow);
        int currentSeatNumber = 1;

        System.out.println("Generating " + numberOfSeats + " seats for " + section.getDisplayName()
                + " in " + totalRows + " rows with " + seatsPerRow + " seats per row");

        for (int row = 1; row <= totalRows; row++) {
            for (int col = 1; col <= seatsPerRow && currentSeatNumber <= numberOfSeats; col++) {
                // Generate unique seat number with theater ID: T1-V-R1-C1, T2-A-R1-C1, T3-B-R1-C1
                String seatNumber = generateSeatNumberWithTheater(theaterId, section, row, col);

                // Check if seat already exists for this theater and update it, or create new
                Optional<TheaterSeat> existingSeat = theaterSeatRepository.findBySeatNumber(seatNumber);
                TheaterSeat seat;

                if (existingSeat.isPresent()) {
                    // Update existing seat
                    seat = existingSeat.get();
                    seat.setSeatSection(section);
                    seat.setRowNumber(row);
                    seat.setColumnNumber(col);
                    seat.setSeatStatus(SeatStatus.AVAILABLE);
                    seat.setIsActive(true);
                } else {
                    // Create new seat
                    seat = new TheaterSeat(theater, seatNumber, section, row, col);
                    seat.setSeatStatus(SeatStatus.AVAILABLE);
                    seat.setIsActive(true);
                }

                theaterSeatRepository.save(seat);
                generatedSeats.add(seat);
                currentSeatNumber++;
            }
        }

        // Update theater's current seats count
        updateTheaterCurrentSeats(theaterId);

        System.out.println("Successfully generated " + generatedSeats.size() + " seats for " + section.getDisplayName());
        return generatedSeats;
    }

    /**
     * Generate unique seat number with theater ID prefix
     * Format: T1-V-R1-C1, T2-A-R1-C1, T3-B-R1-C1
     */
    private String generateSeatNumberWithTheater(Long theaterId, SeatSection section, int row, int col) {
        return String.format("T%d-%s-R%d-C%d", theaterId, section.getPrefix(), row, col);
    }

    /**
     * Replace/regenerate seats for a specific section
     */
    @Transactional
    public List<TheaterSeat> replaceSeatSection(Long theaterId, SeatSection section, int numberOfSeats, int seatsPerRow) {
        // First get existing seats in this section for this theater
        List<TheaterSeat> existingSectionSeats = theaterSeatRepository.findByTheaterIdAndSeatSection(theaterId, section);

        // Check if any seats are occupied or reserved before deletion
        long occupiedOrReserved = existingSectionSeats.stream()
                .mapToLong(seat -> (seat.getSeatStatus() == SeatStatus.OCCUPIED
                || seat.getSeatStatus() == SeatStatus.RESERVED) ? 1 : 0)
                .sum();

        if (occupiedOrReserved > 0) {
            throw new RuntimeException(
                    "Cannot replace section. " + occupiedOrReserved + " seats are occupied or reserved."
            );
        }

        // Hard delete existing seats in this section
        theaterSeatRepository.deleteAll(existingSectionSeats);

        // Generate new seats
        List<TheaterSeat> newSeats = generateSeatsForSection(theaterId, section, numberOfSeats, seatsPerRow);

        // Update theater's current seats count
        updateTheaterCurrentSeats(theaterId);

        return newSeats;
    }

    /**
     * Update theater's current seats count based on actual seats in database
     */
    private void updateTheaterCurrentSeats(Long theaterId) {
        long actualCurrentSeats = countActiveSeatsByTheaterId(theaterId);
        Theater theater = theaterService.getTheaterById(theaterId)
                .orElseThrow(() -> new RuntimeException("Theater not found"));
        theater.setCurrentSeats((int) actualCurrentSeats);
        theaterService.updateTheater(theaterId, theater);
    }

    /**
     * Get seat statistics for a specific theater
     */
    public SeatStatistics getSeatStatistics(Long theaterId) {
        long totalSeats = theaterSeatRepository.countByTheaterId(theaterId);
        long availableSeats = theaterSeatRepository.countAvailableSeatsByTheaterId(theaterId);
        long occupiedSeats = countSeatsByTheaterIdAndStatus(theaterId, SeatStatus.OCCUPIED);
        long reservedSeats = countSeatsByTheaterIdAndStatus(theaterId, SeatStatus.RESERVED);

        long vipSeats = countSeatsByTheaterIdAndSection(theaterId, SeatSection.VIP);
        long sectionASeats = countSeatsByTheaterIdAndSection(theaterId, SeatSection.SECTION_A);
        long sectionBSeats = countSeatsByTheaterIdAndSection(theaterId, SeatSection.SECTION_B);

        return new SeatStatistics(totalSeats, availableSeats, occupiedSeats, reservedSeats,
                vipSeats, sectionASeats, sectionBSeats);
    }

    /**
     * Update seat status
     */
    public TheaterSeat updateSeatStatus(Long seatId, SeatStatus newStatus) {
        Optional<TheaterSeat> seatOpt = theaterSeatRepository.findById(seatId);
        if (seatOpt.isEmpty()) {
            throw new RuntimeException("Seat not found with ID: " + seatId);
        }

        TheaterSeat seat = seatOpt.get();
        seat.setSeatStatus(newStatus);
        return theaterSeatRepository.save(seat);
    }

    /**
     * Delete all seats for a specific theater (when theater is deleted)
     */
    @Transactional
    public void deleteSeatsByTheaterId(Long theaterId) {
        try {
            System.out.println("Deleting all seats for theater ID: " + theaterId);
            List<TheaterSeat> allTheaterSeats = theaterSeatRepository.findByTheaterId(theaterId);

            // Hard delete all seats
            theaterSeatRepository.deleteByTheaterId(theaterId);
            System.out.println("Successfully deleted " + allTheaterSeats.size() + " seats for theater ID: " + theaterId);
        } catch (Exception e) {
            System.err.println("Error deleting seats for theater ID " + theaterId + ": " + e.getMessage());
            throw new RuntimeException("Failed to delete theater seats: " + e.getMessage(), e);
        }
    }

    /**
     * Delete a specific seat
     */
    @Transactional
    public void deleteSeat(Long seatId) {
        Optional<TheaterSeat> seatOpt = theaterSeatRepository.findById(seatId);
        if (seatOpt.isEmpty()) {
            throw new RuntimeException("Seat not found with ID: " + seatId);
        }

        TheaterSeat seat = seatOpt.get();

        // Check if seat is occupied or reserved
        if (seat.getSeatStatus() == SeatStatus.OCCUPIED) {
            throw new RuntimeException("Cannot delete an occupied seat: " + seat.getSeatNumber());
        }
        if (seat.getSeatStatus() == SeatStatus.RESERVED) {
            throw new RuntimeException("Cannot delete a reserved seat: " + seat.getSeatNumber());
        }

        // Hard delete the seat
        theaterSeatRepository.deleteById(seatId);

        // Update theater's current seats count
        updateTheaterCurrentSeats(seat.getTheater().getId());
    }

    /**
     * Delete all seats in a specific section
     */
    @Transactional
    public void deleteSectionSeats(Long theaterId, SeatSection section) {
        List<TheaterSeat> sectionSeats = theaterSeatRepository.findByTheaterIdAndSeatSection(theaterId, section);

        // Check if any seats are occupied or reserved
        long occupiedOrReserved = sectionSeats.stream()
                .mapToLong(seat -> (seat.getSeatStatus() == SeatStatus.OCCUPIED
                || seat.getSeatStatus() == SeatStatus.RESERVED) ? 1 : 0)
                .sum();

        if (occupiedOrReserved > 0) {
            throw new RuntimeException(
                    "Cannot delete section. " + occupiedOrReserved + " seats are occupied or reserved."
            );
        }

        // Hard delete all seats in the section
        theaterSeatRepository.deleteAll(sectionSeats);

        // Update theater's current seats count
        updateTheaterCurrentSeats(theaterId);
    }

    /**
     * Get available theaters that can have seats added
     */
    public List<Theater> getAvailableTheatersForSeats() {
        return theaterService.getActiveTheaters();
    }

    /**
     * Get seat capacity information for a theater
     */
    public SeatCapacityInfo getSeatCapacityInfo(Long theaterId) {
        try {
            Theater theater = theaterService.getTheaterById(theaterId)
                    .orElseThrow(() -> new RuntimeException("Theater not found"));

            long totalSeats = theaterSeatRepository.countByTheaterId(theaterId);
            long vipSeats = countSeatsByTheaterIdAndSection(theaterId, SeatSection.VIP);
            long sectionASeats = countSeatsByTheaterIdAndSection(theaterId, SeatSection.SECTION_A);
            long sectionBSeats = countSeatsByTheaterIdAndSection(theaterId, SeatSection.SECTION_B);

            long maxCapacity = theater.getTotalSeats();
            long availableCapacity = maxCapacity - totalSeats;

            System.out.println("SeatCapacityInfo - Max: " + maxCapacity + ", Current: " + totalSeats
                    + ", Available: " + availableCapacity + ", VIP: " + vipSeats
                    + ", A: " + sectionASeats + ", B: " + sectionBSeats);

            return new SeatCapacityInfo(
                    maxCapacity,
                    totalSeats,
                    availableCapacity,
                    vipSeats,
                    sectionASeats,
                    sectionBSeats
            );
        } catch (Exception e) {
            System.err.println("Error in getSeatCapacityInfo: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to get capacity info: " + e.getMessage());
        }
    }

    // Helper methods for counting
    public long countSeatsByTheaterId(Long theaterId) {
        return theaterSeatRepository.countByTheaterId(theaterId);
    }

    public long countActiveSeatsByTheaterId(Long theaterId) {
        return theaterSeatRepository.findAvailableSeatsByTheaterId(theaterId).size();
    }

    public long countAvailableSeatsByTheaterId(Long theaterId) {
        return theaterSeatRepository.countAvailableSeatsByTheaterId(theaterId);
    }

    public long countSeatsByTheaterIdAndStatus(Long theaterId, SeatStatus status) {
        return theaterSeatRepository.countByTheaterIdAndStatus(theaterId, status);
    }

    public long countSeatsByTheaterIdAndSection(Long theaterId, SeatSection section) {
        return theaterSeatRepository.countByTheaterIdAndSection(theaterId, section);
    }

    /**
     * Statistics class for seat data
     */
    public static class SeatStatistics {
        private final long totalSeats;
        private final long availableSeats;
        private final long occupiedSeats;
        private final long reservedSeats;
        private final long vipSeats;
        private final long sectionASeats;
        private final long sectionBSeats;

        public SeatStatistics(long totalSeats, long availableSeats, long occupiedSeats,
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

    /**
     * Inner class for capacity information
     */
    public static class SeatCapacityInfo {
        private final long maxCapacity;
        private final long currentSeats;
        private final long availableCapacity;
        private final long vipSeats;
        private final long sectionASeats;
        private final long sectionBSeats;

        public SeatCapacityInfo(long maxCapacity, long currentSeats, long availableCapacity,
                long vipSeats, long sectionASeats, long sectionBSeats) {
            this.maxCapacity = maxCapacity;
            this.currentSeats = currentSeats;
            this.availableCapacity = availableCapacity;
            this.vipSeats = vipSeats;
            this.sectionASeats = sectionASeats;
            this.sectionBSeats = sectionBSeats;
        }

        // Getters
        public long getMaxCapacity() { return maxCapacity; }
        public long getCurrentSeats() { return currentSeats; }
        public long getAvailableCapacity() { return availableCapacity; }
        public long getVipSeats() { return vipSeats; }
        public long getSectionASeats() { return sectionASeats; }
        public long getSectionBSeats() { return sectionBSeats; }
    }
}