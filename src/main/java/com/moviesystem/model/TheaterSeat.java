package com.moviesystem.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "theater_seats", indexes = {
    @Index(name = "idx_theater_seat_number", columnList = "seatNumber"),
    @Index(name = "idx_theater_seat_section", columnList = "seatSection"),
    @Index(name = "idx_theater_seat_status", columnList = "seatStatus"),
    @Index(name = "idx_theater_seat_position", columnList = "`row_number`, `column_number`"),
    @Index(name = "idx_theater_seat_active", columnList = "isActive"),
    @Index(name = "idx_theater_seat_deleted", columnList = "isDeleted")
})
public class TheaterSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theater_id", nullable = false)
    @NotNull(message = "Theater is required")
    @JsonIgnore
    private Theater theater;

    @Column(name = "seat_number", nullable = false, length = 20)
    @NotBlank(message = "Seat number is required")
    @Size(max = 20, message = "Seat number must not exceed 20 characters")
    private String seatNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "seat_section", nullable = false)
    @NotNull(message = "Seat section is required")
    private SeatSection seatSection;

    @Enumerated(EnumType.STRING)
    @Column(name = "seat_type", nullable = false)
    @NotNull(message = "Seat type is required")
    private SeatType seatType;

    @Enumerated(EnumType.STRING)
    @Column(name = "seat_status", nullable = false)
    @NotNull(message = "Seat status is required")
    private SeatStatus seatStatus = SeatStatus.AVAILABLE;

    @Column(name = "`row_number`", nullable = false)
    @NotNull(message = "Row number is required")
    @Min(value = 1, message = "Row number must be at least 1")
    private Integer rowNumber;

    @Column(name = "`column_number`", nullable = false)
    @NotNull(message = "Column number is required")
    @Min(value = 1, message = "Column number must be at least 1")
    private Integer columnNumber;

    @Column(name = "price_multiplier", nullable = false)
    @NotNull(message = "Price multiplier is required")
    @DecimalMin(value = "0.1", message = "Price multiplier must be at least 0.1")
    @DecimalMax(value = "5.0", message = "Price multiplier must not exceed 5.0")
    private Double priceMultiplier = 1.0;

    @Column(name = "is_active", nullable = false)
    @NotNull(message = "Active status is required")
    private Boolean isActive = true;

    @Column(name = "is_deleted", nullable = false)
    @NotNull(message = "Deleted status is required")
    private Boolean isDeleted = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "deleted_reason")
    private String deletedReason;

    // Enums
    public enum SeatSection {
        VIP("VIP Section", "V"),
        SECTION_A("Section A", "A"),
        SECTION_B("Section B", "B");

        private final String displayName;
        private final String prefix;

        SeatSection(String displayName, String prefix) {
            this.displayName = displayName;
            this.prefix = prefix;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getPrefix() {
            return prefix;
        }
    }

    public enum SeatType {
        REGULAR("Regular Seat"),
        PREMIUM("Premium Seat"),
        ACCESSIBLE("Accessible Seat");

        private final String displayName;

        SeatType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum SeatStatus {
        AVAILABLE("Available"),
        OCCUPIED("Occupied"),
        RESERVED("Reserved"),
        BLOCKED("Temporarily Blocked"),
        MAINTENANCE("Under Maintenance"),
        OUT_OF_ORDER("Out of Order");

        private final String displayName;

        SeatStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // Constructors
    public TheaterSeat() {
    }

    public TheaterSeat(Theater theater, String seatNumber, SeatSection seatSection,
            Integer rowNumber, Integer columnNumber) {
        this.theater = theater;
        this.seatNumber = seatNumber;
        this.seatSection = seatSection;
        this.seatType = SeatType.REGULAR; // Default type
        this.seatStatus = SeatStatus.AVAILABLE;
        this.rowNumber = rowNumber;
        this.columnNumber = columnNumber;
        this.priceMultiplier = calculatePriceMultiplier(seatSection);
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Helper method to calculate price multiplier based on section
    private Double calculatePriceMultiplier(SeatSection section) {
        switch (section) {
            case VIP:
                return 2.0;
            case SECTION_A:
                return 1.5;
            case SECTION_B:
                return 1.2;
            default:
                return 1.0;
        }
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Theater getTheater() {
        return theater;
    }

    public void setTheater(Theater theater) {
        this.theater = theater;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public SeatSection getSeatSection() {
        return seatSection;
    }

    public void setSeatSection(SeatSection seatSection) {
        this.seatSection = seatSection;
        // Update price multiplier when section changes
        if (seatSection != null) {
            this.priceMultiplier = calculatePriceMultiplier(seatSection);
        }
    }

    public SeatType getSeatType() {
        return seatType;
    }

    public void setSeatType(SeatType seatType) {
        this.seatType = seatType;
    }

    public SeatStatus getSeatStatus() {
        return seatStatus;
    }

    public void setSeatStatus(SeatStatus seatStatus) {
        this.seatStatus = seatStatus;
    }

    public Integer getRowNumber() {
        return rowNumber;
    }

    public void setRowNumber(Integer rowNumber) {
        this.rowNumber = rowNumber;
    }

    public Integer getColumnNumber() {
        return columnNumber;
    }

    public void setColumnNumber(Integer columnNumber) {
        this.columnNumber = columnNumber;
    }

    public Double getPriceMultiplier() {
        return priceMultiplier;
    }

    public void setPriceMultiplier(Double priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public String getDeletedReason() {
        return deletedReason;
    }

    public void setDeletedReason(String deletedReason) {
        this.deletedReason = deletedReason;
    }

    // Helper method for soft delete
    public void softDelete(String reason) {
        this.isDeleted = true;
        this.deletedAt = LocalDateTime.now();
        this.deletedReason = reason;
        this.isActive = false;
        this.seatStatus = SeatStatus.OUT_OF_ORDER;
    }

    // Helper methods for seat availability
    public boolean isAvailable() {
        return isActive && !isDeleted && seatStatus == SeatStatus.AVAILABLE;
    }

    public boolean isOccupied() {
        return seatStatus == SeatStatus.OCCUPIED;
    }

    public boolean isReserved() {
        return seatStatus == SeatStatus.RESERVED;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}