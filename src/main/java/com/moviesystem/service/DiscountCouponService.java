package com.moviesystem.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.moviesystem.model.DiscountCoupon;
import com.moviesystem.repository.DiscountCouponRepository;

@Service
@Transactional
public class DiscountCouponService {

    @Autowired
    private DiscountCouponRepository discountCouponRepository;

    /**
     * Get all coupons
     */
    public List<DiscountCoupon> getAllCoupons() {
        return discountCouponRepository.findAll();
    }

    /**
     * Get coupon by ID
     */
    public Optional<DiscountCoupon> getCouponById(Long id) {
        return discountCouponRepository.findById(id);
    }

    /**
     * Get all active coupons
     */
    public List<DiscountCoupon> getActiveCoupons() {
        return discountCouponRepository.findByActiveTrue();
    }

    /**
     * Get all valid (currently applicable) coupons
     */
    public List<DiscountCoupon> getValidCoupons() {
        return discountCouponRepository.findValidCoupons();
    }

    /**
     * Find coupon by code (case-insensitive)
     */
    public Optional<DiscountCoupon> findCouponByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return Optional.empty();
        }
        return discountCouponRepository.findByCouponCodeIgnoreCase(code.trim());
    }

    /**
     * Find valid coupon by code
     */
    public Optional<DiscountCoupon> findValidCouponByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return Optional.empty();
        }
        return discountCouponRepository.findValidCouponByCode(code.trim());
    }

    /**
     * Check if a coupon code is valid
     */
    public boolean isValidCoupon(String code) {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }
        return discountCouponRepository.isValidCoupon(code.trim());
    }

    /**
     * Get validation error message if coupon is invalid
     */
    public String getValidationError(String code) {
        if (code == null || code.trim().isEmpty()) {
            return "Coupon code is required";
        }

        Optional<DiscountCoupon> couponOpt = findCouponByCode(code);
        if (couponOpt.isEmpty()) {
            return "Coupon code not found";
        }

        DiscountCoupon coupon = couponOpt.get();

        if (!coupon.isActive()) {
            return "Coupon is inactive";
        }

        if (coupon.isUsageLimitReached()) {
            return "Coupon usage limit has been reached";
        }

        java.time.LocalDate today = java.time.LocalDate.now();
        if (today.isBefore(coupon.getValidFrom())) {
            return "Coupon is not yet valid";
        }

        if (today.isAfter(coupon.getValidUntil())) {
            return "Coupon has expired";
        }

        return null; // Valid coupon
    }

    /**
     * Calculate discount amount for a given price
     */
    public BigDecimal calculateDiscount(String couponCode, BigDecimal totalAmount) {
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        Optional<DiscountCoupon> couponOpt = findValidCouponByCode(couponCode);
        if (couponOpt.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return couponOpt.get().calculateDiscount(totalAmount);
    }

    /**
     * Validate coupon and return discount information
     */
    public CouponValidationResult validateCoupon(String code, BigDecimal totalAmount) {
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return new CouponValidationResult(false, "Invalid total amount", null, BigDecimal.ZERO);
        }

        String validationError = getValidationError(code);
        if (validationError != null) {
            return new CouponValidationResult(false, validationError, null, BigDecimal.ZERO);
        }

        Optional<DiscountCoupon> couponOpt = findValidCouponByCode(code);
        if (couponOpt.isEmpty()) {
            return new CouponValidationResult(false, "Coupon not found", null, BigDecimal.ZERO);
        }

        DiscountCoupon coupon = couponOpt.get();
        BigDecimal discountAmount = coupon.calculateDiscount(totalAmount);

        return new CouponValidationResult(true, "Coupon applied successfully", coupon, discountAmount);
    }

    /**
     * Create a new coupon
     */
    public DiscountCoupon createCoupon(DiscountCoupon coupon) {
        if (coupon.getCouponCode() != null) {
            // Check if coupon already exists
            if (discountCouponRepository.findByCouponCodeIgnoreCase(coupon.getCouponCode().toUpperCase()).isPresent()) {
                throw new RuntimeException("Coupon with code '" + coupon.getCouponCode() + "' already exists");
            }
        }

        // Validate dates
        if (coupon.getValidFrom() != null && coupon.getValidUntil() != null) {
            if (coupon.getValidUntil().isBefore(coupon.getValidFrom())) {
                throw new RuntimeException("Valid until date must be after valid from date");
            }
        }

        return discountCouponRepository.save(coupon);
    }

    /**
     * Update a coupon
     */
    public DiscountCoupon updateCoupon(Long id, DiscountCoupon updatedCoupon) {
        Optional<DiscountCoupon> couponOpt = discountCouponRepository.findById(id);
        
        if (couponOpt.isEmpty()) {
            throw new RuntimeException("Coupon not found with id: " + id);
        }
        
        DiscountCoupon coupon = couponOpt.get();
        
        // Can only update coupon code if it hasn't been used yet
        if (updatedCoupon.getCouponCode() != null && 
            !updatedCoupon.getCouponCode().equals(coupon.getCouponCode())) {
            // Check if new code already exists
            Optional<DiscountCoupon> existingCoupon = discountCouponRepository.findByCouponCodeIgnoreCase(updatedCoupon.getCouponCode());
            if (existingCoupon.isPresent()) {
                throw new RuntimeException("Coupon code '" + updatedCoupon.getCouponCode() + "' already exists!");
            }
            if (coupon.getTimesUsed() > 0) {
                throw new RuntimeException("Cannot change coupon code after it has been used");
            }
            coupon.setCouponCode(updatedCoupon.getCouponCode());
        }
        
        // Only update allowed fields
        if (updatedCoupon.getDescription() != null && !updatedCoupon.getDescription().trim().isEmpty()) {
            coupon.setDescription(updatedCoupon.getDescription().trim());
        } else if (updatedCoupon.getDescription() != null && updatedCoupon.getDescription().trim().isEmpty()) {
            coupon.setDescription(null); // Allow clearing description
        }
        
        if (updatedCoupon.getDiscountValue() != null) {
            coupon.setDiscountValue(updatedCoupon.getDiscountValue());
        }
        if (updatedCoupon.getMinimumAmount() != null) {
            coupon.setMinimumAmount(updatedCoupon.getMinimumAmount());
        }
        if (updatedCoupon.getMaximumDiscount() != null) {
            coupon.setMaximumDiscount(updatedCoupon.getMaximumDiscount());
        }
        if (updatedCoupon.getValidFrom() != null) {
            coupon.setValidFrom(updatedCoupon.getValidFrom());
        }
        if (updatedCoupon.getValidUntil() != null) {
            coupon.setValidUntil(updatedCoupon.getValidUntil());
        }
        // Can update active status
        coupon.setActive(updatedCoupon.isActive());

        // Validate dates
        if (coupon.getValidUntil().isBefore(coupon.getValidFrom())) {
            throw new RuntimeException("Valid until date must be after valid from date");
        }

        return discountCouponRepository.saveAndFlush(coupon);
    }

    /**
     * Delete a coupon
     */
    public void deleteCoupon(Long id) {
        if (!discountCouponRepository.existsById(id)) {
            throw new RuntimeException("Coupon not found with id: " + id);
        }
        discountCouponRepository.deleteById(id);
    }

    /**
     * Increment coupon usage
     */
    public void incrementCouponUsage(Long couponId) {
        discountCouponRepository.findById(couponId).ifPresent(coupon -> {
            coupon.setTimesUsed(coupon.getTimesUsed() + 1);
            discountCouponRepository.save(coupon);
        });
    }

    /**
     * Get expired coupons
     */
    public List<DiscountCoupon> getExpiredCoupons() {
        return discountCouponRepository.findExpiredCoupons();
    }

    /**
     * Get upcoming coupons
     */
    public List<DiscountCoupon> getUpcomingCoupons() {
        return discountCouponRepository.findUpcomingCoupons();
    }

    /**
     * Get used up coupons
     */
    public List<DiscountCoupon> getUsedUpCoupons() {
        return discountCouponRepository.findUsedUpCoupons();
    }

    /**
     * Get inactive coupons
     */
    public List<DiscountCoupon> getInactiveCoupons() {
        return discountCouponRepository.findByActiveFalse();
    }

    /**
     * Delete all used up coupons
     */
    public int deleteUsedUpCoupons() {
        List<DiscountCoupon> usedUpCoupons = getUsedUpCoupons();
        if (!usedUpCoupons.isEmpty()) {
            discountCouponRepository.deleteAll(usedUpCoupons);
        }
        return usedUpCoupons.size();
    }

    /**
     * Inner class for coupon validation result
     */
    public static class CouponValidationResult {
        private final boolean valid;
        private final String message;
        private final DiscountCoupon coupon;
        private final BigDecimal discountAmount;

        public CouponValidationResult(boolean valid, String message, DiscountCoupon coupon, BigDecimal discountAmount) {
            this.valid = valid;
            this.message = message;
            this.coupon = coupon;
            this.discountAmount = discountAmount;
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }

        public DiscountCoupon getCoupon() {
            return coupon;
        }

        public BigDecimal getDiscountAmount() {
            return discountAmount;
        }
    }
}
