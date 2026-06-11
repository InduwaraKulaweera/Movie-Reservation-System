package com.moviesystem.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.moviesystem.model.MovieBooking;
import com.moviesystem.model.Payment;
import com.moviesystem.model.Payment.PaymentMethod;
import com.moviesystem.model.Payment.PaymentStatus;
import com.moviesystem.model.User;
import com.moviesystem.repository.MovieBookingRepository;
import com.moviesystem.repository.PaymentRepository;
import com.moviesystem.repository.UserRepository;

@Service
@Transactional
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private MovieBookingRepository movieBookingRepository;
    
    @Autowired
    private UserRepository userRepository;

    // Create payment for booking
    @Transactional
    public Payment createPaymentForBooking(Long bookingId, Long userId) {
        try {
            // Check if payment already exists
            Optional<Payment> existingPayment = paymentRepository.findByBookingId(bookingId);
            if (existingPayment.isPresent()) {
                logger.info("Payment already exists for booking ID: {}", bookingId);
                return existingPayment.get();
            }

            // Get booking and user
            MovieBooking booking = movieBookingRepository.findById(bookingId)
                    .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + bookingId));
            
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

            // Calculate total amount from booking - convert Double to BigDecimal
            BigDecimal totalAmount = BigDecimal.valueOf(booking.getTotalPrice());
            
            if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("Invalid payment amount for booking: " + bookingId);
            }

            // Create payment with default method (can be changed during checkout)
            Payment payment = new Payment(booking, user, totalAmount, PaymentMethod.CREDIT_CARD);
            payment.setPaymentStatus(PaymentStatus.PENDING);
            
            Payment savedPayment = paymentRepository.save(payment);
            logger.info("Created payment for booking {}: Payment ID {}, Amount: {}", 
                    bookingId, savedPayment.getId(), totalAmount);
            
            return savedPayment;

        } catch (Exception e) {
            logger.error("Error creating payment for booking {}: {}", bookingId, e.getMessage(), e);
            throw new RuntimeException("Failed to create payment: " + e.getMessage(), e);
        }
    }

    // Process payment
    @Transactional
    public Payment processPayment(Long paymentId, PaymentMethod paymentMethod) {
        try {
            Payment payment = paymentRepository.findById(paymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found with ID: " + paymentId));

            // Set payment method
            payment.setPaymentMethod(paymentMethod);
            payment.setPaymentStatus(PaymentStatus.PROCESSING);
            payment.setPaymentProcessedAt(LocalDateTime.now());

            // Simulate payment gateway processing (replace with actual gateway integration)
            boolean paymentSuccess = simulatePaymentGateway(payment);
            
            if (paymentSuccess) {
                payment.setPaymentStatus(PaymentStatus.COMPLETED);
                payment.setPaymentGatewayResponse("Payment completed successfully");
                logger.info("Payment {} completed successfully. Amount: {}", paymentId, payment.getFinalAmount());
            } else {
                payment.setPaymentStatus(PaymentStatus.FAILED);
                payment.setPaymentGatewayResponse("Payment failed - gateway error");
                logger.error("Payment {} failed during gateway processing", paymentId);
            }

            return paymentRepository.save(payment);

        } catch (Exception e) {
            logger.error("Error processing payment {}: {}", paymentId, e.getMessage(), e);
            
            // Update payment status to failed if it exists
            try {
                Payment payment = paymentRepository.findById(paymentId).orElse(null);
                if (payment != null) {
                    payment.setPaymentStatus(PaymentStatus.FAILED);
                    payment.setPaymentGatewayResponse("Payment failed: " + e.getMessage());
                    paymentRepository.save(payment);
                }
            } catch (Exception updateError) {
                logger.error("Failed to update payment status to failed: {}", updateError.getMessage());
            }
            
            throw new RuntimeException("Payment processing failed: " + e.getMessage(), e);
        }
    }

    // Simulate payment gateway (replace with real implementation)
    private boolean simulatePaymentGateway(Payment payment) {
        try {
            // Simulate processing delay
            Thread.sleep(1000);
            
            // Simulate 95% success rate
            return Math.random() > 0.05;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    // Get payment by ID
    @Transactional(readOnly = true)
    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + id));
    }

    // Get payment by booking ID
    @Transactional(readOnly = true)
    public Optional<Payment> getPaymentByBookingId(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId);
    }

    // Get payments by user
    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByUserId(Long userId) {
        return paymentRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // Analytics methods
    @Transactional(readOnly = true)
    public BigDecimal getTotalRevenue() {
        return paymentRepository.getTotalRevenue();
    }

    @Transactional(readOnly = true)
    public BigDecimal getDailyRevenue() {
        return paymentRepository.getDailyRevenue(LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public BigDecimal getMonthlyRevenue(LocalDateTime date) {
        return paymentRepository.getMonthlyRevenue(date);
    }

    @Transactional(readOnly = true)
    public BigDecimal getWeeklyRevenue() {
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusWeeks(1);
        return paymentRepository.getWeeklyRevenue(oneWeekAgo);
    }

    @Transactional(readOnly = true)
    public List<Object[]> getDailyRevenueForPeriod(int days) {
        return paymentRepository.getDailyRevenueForPeriod(days);
    }

    @Transactional(readOnly = true)
    public Long getTotalPaymentCount() {
        return paymentRepository.getTotalPaymentCount();
    }

    @Transactional(readOnly = true)
    public Long getSuccessfulPaymentCount() {
        return paymentRepository.getSuccessfulPaymentCount();
    }

    @Transactional(readOnly = true)
    public Long getFailedPaymentCount() {
        return paymentRepository.getFailedPaymentCount();
    }

    @Transactional(readOnly = true)
    public Long getMonthlyPaymentCount() {
        return paymentRepository.getMonthlyPaymentCount(LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalDiscountAmount() {
        return paymentRepository.getTotalDiscountAmount();
    }

    @Transactional(readOnly = true)
    public Long getTotalDiscountUsage() {
        return paymentRepository.getTotalDiscountUsage();
    }

    @Transactional(readOnly = true)
    public List<Object[]> getPaymentMethodStatistics() {
        return paymentRepository.getPaymentMethodStatistics();
    }

    @Transactional(readOnly = true)
    public List<Object[]> getTopSpenders() {
        return paymentRepository.getTopSpenders();
    }

    @Transactional(readOnly = true)
    public List<Payment> getRecentPayments(int limit) {
        return paymentRepository.findRecentPayments(PageRequest.of(0, limit));
    }

    @Transactional(readOnly = true)
    public List<Object[]> getDiscountUsageByCode() {
        return paymentRepository.getDiscountUsageByCode();
    }

    // Check if payment exists for booking
    @Transactional(readOnly = true)
    public boolean paymentExistsForBooking(Long bookingId) {
        return paymentRepository.existsByBookingId(bookingId);
    }

    // Save payment
    @Transactional
    public Payment savePayment(Payment payment) {
        return paymentRepository.save(payment);
    }
}