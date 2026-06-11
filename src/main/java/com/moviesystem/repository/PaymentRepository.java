package com.moviesystem.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.moviesystem.model.Payment;
import com.moviesystem.model.Payment.PaymentStatus;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    // Find payment by booking ID
    Optional<Payment> findByBookingId(Long bookingId);
    
    // Find payment by user ID
    List<Payment> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    // Find payment by payment code
    Optional<Payment> findByPaymentCode(String paymentCode);
    
    // Find payment by transaction ID
    Optional<Payment> findByTransactionId(String transactionId);
    
    // Find payments by status
    List<Payment> findByPaymentStatus(PaymentStatus status);
    
    // Find payments by payment method
    @Query("SELECT p FROM Payment p WHERE p.paymentMethod = :method ORDER BY p.createdAt DESC")
    List<Payment> findByPaymentMethod(@Param("method") Payment.PaymentMethod method);
    
    // Revenue tracking queries
    @Query("SELECT COALESCE(SUM(p.finalAmount), 0) FROM Payment p WHERE p.paymentStatus = 'COMPLETED'")
    BigDecimal getTotalRevenue();
    
    @Query("SELECT COALESCE(SUM(p.finalAmount), 0) FROM Payment p WHERE p.paymentStatus = 'COMPLETED' AND DATE(p.paymentProcessedAt) = DATE(:date)")
    BigDecimal getDailyRevenue(@Param("date") LocalDateTime date);
    
    @Query("SELECT COALESCE(SUM(p.finalAmount), 0) FROM Payment p WHERE p.paymentStatus = 'COMPLETED' AND YEAR(p.paymentProcessedAt) = YEAR(:date) AND MONTH(p.paymentProcessedAt) = MONTH(:date)")
    BigDecimal getMonthlyRevenue(@Param("date") LocalDateTime date);
    
    @Query("SELECT COALESCE(SUM(p.finalAmount), 0) FROM Payment p WHERE p.paymentStatus = 'COMPLETED' AND p.paymentProcessedAt >= :startDate")
    BigDecimal getWeeklyRevenue(@Param("startDate") LocalDateTime startDate);
    
    // Payment count queries
    @Query("SELECT COUNT(p) FROM Payment p")
    Long getTotalPaymentCount();
    
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.paymentStatus = 'COMPLETED'")
    Long getSuccessfulPaymentCount();
    
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.paymentStatus = 'FAILED'")
    Long getFailedPaymentCount();
    
    @Query("SELECT COUNT(p) FROM Payment p WHERE YEAR(p.createdAt) = YEAR(:date) AND MONTH(p.createdAt) = MONTH(:date)")
    Long getMonthlyPaymentCount(@Param("date") LocalDateTime date);
    
    // Discount analytics queries
    @Query("SELECT COALESCE(SUM(p.discountAmount), 0) FROM Payment p WHERE p.paymentStatus = 'COMPLETED' AND p.discountAmount > 0")
    BigDecimal getTotalDiscountAmount();
    
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.paymentStatus = 'COMPLETED' AND p.discountAmount > 0")
    Long getTotalDiscountUsage();
    
    // Payment method statistics
    @Query("SELECT p.paymentMethod, COUNT(p) FROM Payment p WHERE p.paymentStatus = 'COMPLETED' GROUP BY p.paymentMethod")
    List<Object[]> getPaymentMethodStatistics();
    
    // Top spenders query
    @Query("SELECT p.user.email, p.user.fullName, SUM(p.finalAmount) as totalSpent FROM Payment p WHERE p.paymentStatus = 'COMPLETED' GROUP BY p.user ORDER BY totalSpent DESC")
    List<Object[]> getTopSpenders();
    
    // Recent payments
    @Query("SELECT p FROM Payment p ORDER BY p.createdAt DESC")
    List<Payment> findRecentPayments(org.springframework.data.domain.Pageable pageable);
    
    // Discount usage by code
    @Query("SELECT p.discountAmount, COUNT(p) FROM Payment p WHERE p.paymentStatus = 'COMPLETED' AND p.discountAmount > 0 GROUP BY p.discountAmount")
    List<Object[]> getDiscountUsageByCode();
    
    // Daily revenue for period
    @Query("SELECT DATE(p.createdAt), SUM(p.finalAmount) FROM Payment p WHERE p.paymentStatus = 'COMPLETED' AND p.createdAt >= :startDate GROUP BY DATE(p.createdAt) ORDER BY DATE(p.createdAt)")
    List<Object[]> getDailyRevenueForPeriod(@Param("startDate") LocalDateTime startDate);
    
    default List<Object[]> getDailyRevenueForPeriod(int days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        return getDailyRevenueForPeriod(startDate);
    }
    
    // Check if payment exists for booking
    boolean existsByBookingId(Long bookingId);
}