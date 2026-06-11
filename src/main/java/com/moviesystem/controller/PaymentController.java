package com.moviesystem.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.moviesystem.model.MovieBooking;
import com.moviesystem.model.Payment;
import com.moviesystem.model.Payment.PaymentMethod;
import com.moviesystem.model.Payment.PaymentStatus;
import com.moviesystem.service.MovieBookingService;
import com.moviesystem.service.PaymentService;
import com.moviesystem.service.DiscountCouponService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/payment")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private MovieBookingService movieBookingService;
    
    @Autowired
    private DiscountCouponService discountCouponService;

    // Show checkout page
    @GetMapping("/checkout/{bookingId}")
    public String showCheckout(@PathVariable Long bookingId, HttpSession session, Model model) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return "redirect:/auth/login";
            }

            // Get booking details
            MovieBooking booking = movieBookingService.getBookingById(bookingId);
            if (booking == null) {
                return "redirect:/client/bookings?error=Booking not found";
            }

            // Verify user owns this booking
            if (!booking.getUser().getId().equals(userId)) {
                return "redirect:/client/bookings?error=Access denied";
            }

            // Get or create payment
            Payment payment = paymentService.getPaymentByBookingId(bookingId)
                    .orElseGet(() -> paymentService.createPaymentForBooking(bookingId, userId));

            // Add data to model
            model.addAttribute("booking", booking);
            model.addAttribute("payment", payment);
            model.addAttribute("paymentMethods", PaymentMethod.values());

            return "client/checkout";

        } catch (Exception e) {
            logger.error("Error showing checkout page for booking {}: {}", bookingId, e.getMessage(), e);
            return "redirect:/client/bookings?error=Failed to load checkout page";
        }
    }

    // Get payment ID by booking reference (for payment page)
    @GetMapping("/api/by-booking")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getPaymentByBookingReference(
            @RequestParam String reference,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                response.put("success", false);
                response.put("message", "User not logged in");
                return ResponseEntity.badRequest().body(response);
            }

            // Find booking by reference
            MovieBooking booking = movieBookingService.getBookingByReference(reference)
                    .orElse(null);
            if (booking == null || !booking.getUser().getId().equals(userId)) {
                response.put("success", false);
                response.put("message", "Booking not found");
                return ResponseEntity.badRequest().body(response);
            }

            // Get or create payment
            Payment payment = paymentService.getPaymentByBookingId(booking.getId())
                    .orElseGet(() -> paymentService.createPaymentForBooking(booking.getId(), userId));

            response.put("success", true);
            response.put("paymentId", payment.getId());
            response.put("totalAmount", payment.getTotalAmount());
            response.put("finalAmount", payment.getFinalAmount());
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error getting payment by booking reference: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Process payment
    @PostMapping("/process")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> processPayment(
            @RequestParam Long paymentId,
            @RequestParam String paymentMethod,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                response.put("success", false);
                response.put("message", "User not logged in");
                return ResponseEntity.badRequest().body(response);
            }

            // Validate payment method
            PaymentMethod method;
            try {
                method = PaymentMethod.valueOf(paymentMethod.toUpperCase());
            } catch (IllegalArgumentException e) {
                response.put("success", false);
                response.put("message", "Invalid payment method");
                return ResponseEntity.badRequest().body(response);
            }

            // Process payment
            Payment processedPayment = paymentService.processPayment(paymentId, method);
            
            response.put("success", true);
            response.put("paymentId", processedPayment.getId());
            response.put("transactionId", processedPayment.getTransactionId());
            response.put("paymentStatus", processedPayment.getPaymentStatus().toString());
            response.put("finalAmount", processedPayment.getFinalAmount());
            
            if (processedPayment.getPaymentStatus() == Payment.PaymentStatus.COMPLETED) {
                response.put("message", "Payment completed successfully!");
                response.put("redirectUrl", "/payment/success/" + processedPayment.getId());
            } else {
                response.put("message", "Payment failed. Please try again.");
                response.put("redirectUrl", "/payment/failure/" + processedPayment.getId());
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error processing payment: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Payment processing failed: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/success/{paymentId}")
    public String paymentSuccess(@PathVariable Long paymentId, Model model, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return "redirect:/auth/login";
            }

            Payment payment = paymentService.getPaymentById(paymentId);
            
            // Verify user owns this payment
            if (!payment.getUser().getId().equals(userId)) {
                return "redirect:/client/bookings?error=Access denied";
            }

            model.addAttribute("payment", payment);
            model.addAttribute("booking", payment.getBooking());

            return "client/payment-success";

        } catch (Exception e) {
            logger.error("Error showing payment success page: {}", e.getMessage(), e);
            return "redirect:/client/bookings?error=Failed to load payment details";
        }
    }

    // Payment failure page
    @GetMapping("/failure/{paymentId}")
    public String paymentFailure(@PathVariable Long paymentId, Model model, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return "redirect:/auth/login";
            }

            Payment payment = paymentService.getPaymentById(paymentId);
            
            // Verify user owns this payment
            if (!payment.getUser().getId().equals(userId)) {
                return "redirect:/client/bookings?error=Access denied";
            }

            model.addAttribute("payment", payment);
            model.addAttribute("booking", payment.getBooking());

            return "client/payment-failure";

        } catch (Exception e) {
            logger.error("Error showing payment failure page: {}", e.getMessage(), e);
            return "redirect:/client/bookings?error=Failed to load payment details";
        }
    }

    // Get payment details (API)
    @GetMapping("/api/details/{paymentId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getPaymentDetails(@PathVariable Long paymentId, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "User not logged in"));
            }

            Payment payment = paymentService.getPaymentById(paymentId);
            
            // Verify user owns this payment
            if (!payment.getUser().getId().equals(userId)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Access denied"));
            }

            Map<String, Object> response = new HashMap<>();
            response.put("id", payment.getId());
            response.put("paymentCode", payment.getPaymentCode());
            response.put("totalAmount", payment.getTotalAmount());
            response.put("discountAmount", payment.getDiscountAmount());
            response.put("finalAmount", payment.getFinalAmount());
            response.put("paymentStatus", payment.getPaymentStatus().toString());
            response.put("paymentMethod", payment.getPaymentMethod().toString());
            response.put("transactionId", payment.getTransactionId());
            response.put("createdAt", payment.getCreatedAt());
            response.put("paymentProcessedAt", payment.getPaymentProcessedAt());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error getting payment details: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to get payment details"));
        }
    }

    // Get user payments (API)
    @GetMapping("/api/user-payments")
    @ResponseBody
    public ResponseEntity<List<Payment>> getUserPayments(HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.badRequest().build();
            }

            List<Payment> payments = paymentService.getPaymentsByUserId(userId);
            return ResponseEntity.ok(payments);

        } catch (Exception e) {
            logger.error("Error getting user payments: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    // Retry payment
    @PostMapping("/retry/{paymentId}")
    public String retryPayment(@PathVariable Long paymentId, 
                              @RequestParam String paymentMethod,
                              HttpSession session, 
                              RedirectAttributes redirectAttributes) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return "redirect:/auth/login";
            }

            PaymentMethod method = PaymentMethod.valueOf(paymentMethod.toUpperCase());
            Payment processedPayment = paymentService.processPayment(paymentId, method);
            
            if (processedPayment.getPaymentStatus() == Payment.PaymentStatus.COMPLETED) {
                redirectAttributes.addFlashAttribute("success", "Payment completed successfully!");
                return "redirect:/payment/success/" + processedPayment.getId();
            } else {
                redirectAttributes.addFlashAttribute("error", "Payment failed. Please try again.");
                return "redirect:/payment/failure/" + processedPayment.getId();
            }

        } catch (Exception e) {
            logger.error("Error retrying payment: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Payment processing failed: " + e.getMessage());
            return "redirect:/payment/failure/" + paymentId;
        }
    }

    // API endpoint to validate and apply coupon
    @PostMapping("/api/validate-coupon")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> validateCoupon(
            @RequestParam String couponCode,
            @RequestParam Long paymentId,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                response.put("success", false);
                response.put("message", "User not logged in");
                return ResponseEntity.badRequest().body(response);
            }

            // Get payment
            Payment payment = paymentService.getPaymentById(paymentId);
            
            // Verify user owns this payment
            if (!payment.getUser().getId().equals(userId)) {
                response.put("success", false);
                response.put("message", "Access denied");
                return ResponseEntity.badRequest().body(response);
            }

            // Validate coupon
            DiscountCouponService.CouponValidationResult validationResult = 
                discountCouponService.validateCoupon(couponCode, payment.getTotalAmount());

            if (!validationResult.isValid()) {
                response.put("success", false);
                response.put("message", validationResult.getMessage());
                return ResponseEntity.badRequest().body(response);
            }

            // Apply coupon to payment
            BigDecimal discountAmount = validationResult.getDiscountAmount();
            BigDecimal finalAmount = payment.getTotalAmount().subtract(discountAmount);

            payment.setCouponCode(couponCode.toUpperCase());
            payment.setAppliedCoupon(validationResult.getCoupon());
            payment.setDiscountAmount(discountAmount);
            payment.setFinalAmount(finalAmount);

            paymentService.savePayment(payment);

            // Increment coupon usage
            if (validationResult.getCoupon() != null) {
                discountCouponService.incrementCouponUsage(validationResult.getCoupon().getId());
            }

            response.put("success", true);
            response.put("message", "Coupon applied successfully");
            response.put("discountAmount", discountAmount);
            response.put("finalAmount", finalAmount);
            response.put("formattedDiscount", validationResult.getCoupon().getFormattedDiscount());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error validating coupon: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Error validating coupon: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // API endpoint to remove coupon
    @PostMapping("/api/remove-coupon")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeCoupon(
            @RequestParam Long paymentId,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                response.put("success", false);
                response.put("message", "User not logged in");
                return ResponseEntity.badRequest().body(response);
            }

            // Get payment
            Payment payment = paymentService.getPaymentById(paymentId);
            
            // Verify user owns this payment
            if (!payment.getUser().getId().equals(userId)) {
                response.put("success", false);
                response.put("message", "Access denied");
                return ResponseEntity.badRequest().body(response);
            }

            // Remove coupon
            payment.setCouponCode(null);
            payment.setAppliedCoupon(null);
            payment.setDiscountAmount(BigDecimal.ZERO);
            payment.setFinalAmount(payment.getTotalAmount());

            paymentService.savePayment(payment);

            response.put("success", true);
            response.put("message", "Coupon removed");
            response.put("finalAmount", payment.getTotalAmount());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error removing coupon: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Error removing coupon");
            return ResponseEntity.badRequest().body(response);
        }
    }
}