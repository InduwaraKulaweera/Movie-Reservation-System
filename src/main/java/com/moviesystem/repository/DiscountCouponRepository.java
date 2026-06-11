package com.moviesystem.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.moviesystem.model.DiscountCoupon;

@Repository
public interface DiscountCouponRepository extends JpaRepository<DiscountCoupon, Long> {
    
    // Find coupon by code (case-insensitive)
    Optional<DiscountCoupon> findByCouponCode(String couponCode);
    Optional<DiscountCoupon> findByCouponCodeIgnoreCase(String couponCode);
    
    // Find all active coupons
    List<DiscountCoupon> findByActiveTrue();
    
    // Find active coupons that haven't reached usage limit
    @Query("SELECT c FROM DiscountCoupon c WHERE c.active = true " +
           "AND (c.usageLimit IS NULL OR c.timesUsed < c.usageLimit) " +
           "AND c.validFrom <= CURRENT_DATE " +
           "AND c.validUntil >= CURRENT_DATE")
    List<DiscountCoupon> findValidCoupons();
    
    // Find valid coupon by code
    @Query("SELECT c FROM DiscountCoupon c WHERE UPPER(c.couponCode) = UPPER(:code) " +
           "AND c.active = true " +
           "AND (c.usageLimit IS NULL OR c.timesUsed < c.usageLimit) " +
           "AND c.validFrom <= CURRENT_DATE " +
           "AND c.validUntil >= CURRENT_DATE")
    Optional<DiscountCoupon> findValidCouponByCode(@Param("code") String code);
    
    // Check if coupon is valid
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM DiscountCoupon c " +
           "WHERE UPPER(c.couponCode) = UPPER(:code) " +
           "AND c.active = true " +
           "AND (c.usageLimit IS NULL OR c.timesUsed < c.usageLimit) " +
           "AND c.validFrom <= CURRENT_DATE " +
           "AND c.validUntil >= CURRENT_DATE")
    boolean isValidCoupon(@Param("code") String code);
    
    // Find inactive coupons
    List<DiscountCoupon> findByActiveFalse();
    
    // Find expired coupons
    @Query("SELECT c FROM DiscountCoupon c WHERE c.validUntil < CURRENT_DATE")
    List<DiscountCoupon> findExpiredCoupons();
    
    // Find upcoming coupons (not yet valid)
    @Query("SELECT c FROM DiscountCoupon c WHERE c.validFrom > CURRENT_DATE")
    List<DiscountCoupon> findUpcomingCoupons();
    
    // Find used up coupons
    @Query("SELECT c FROM DiscountCoupon c WHERE c.usageLimit IS NOT NULL AND c.timesUsed >= c.usageLimit")
    List<DiscountCoupon> findUsedUpCoupons();
}
