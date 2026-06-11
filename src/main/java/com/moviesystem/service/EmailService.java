package com.moviesystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.email.from}")
    private String fromEmail;

    @Value("${app.email.sender-name}")
    private String senderName;

    @Value("${app.url}")
    private String appUrl;

    /**
     * Send welcome email to newly registered user
     */
    public void sendWelcomeEmail(String userEmail, String username, String fullName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, senderName);
            helper.setTo(userEmail);
            helper.setSubject("🎬 Welcome to CineVista - Your Ultimate Movie Booking Destination!");

            // Create HTML email content
            String htmlContent = buildWelcomeEmailContent(userEmail, username, fullName);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            System.out.println("✅ Welcome email sent successfully to: " + userEmail);
        } catch (MessagingException e) {
            System.err.println("❌ Error sending welcome email to: " + userEmail);
            System.err.println("Error details: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Unexpected error sending email to: " + userEmail);
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Build HTML content for welcome email
     */
    private String buildWelcomeEmailContent(String username, String fullName, String userEmail) {
        return "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <style>\n" +
                "        body {\n" +
                "            font-family: 'Poppins', Arial, sans-serif;\n" +
                "            background-color: #f9fafb;\n" +
                "            color: #1f2937;\n" +
                "            line-height: 1.6;\n" +
                "        }\n" +
                "        .container {\n" +
                "            max-width: 600px;\n" +
                "            margin: 0 auto;\n" +
                "            background-color: #ffffff;\n" +
                "            border: 1px solid #e5e7eb;\n" +
                "            border-radius: 12px;\n" +
                "            overflow: hidden;\n" +
                "            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);\n" +
                "        }\n" +
                "        .header {\n" +
                "            background: linear-gradient(135deg, #2563eb 0%, #1e40af 100%);\n" +
                "            color: white;\n" +
                "            padding: 40px 20px;\n" +
                "            text-align: center;\n" +
                "        }\n" +
                "        .header h1 {\n" +
                "            margin: 0;\n" +
                "            font-size: 2.5rem;\n" +
                "            font-weight: 700;\n" +
                "        }\n" +
                "        .header-icon {\n" +
                "            font-size: 3rem;\n" +
                "            margin-bottom: 10px;\n" +
                "        }\n" +
                "        .content {\n" +
                "            padding: 40px;\n" +
                "        }\n" +
                "        .greeting {\n" +
                "            font-size: 1.3rem;\n" +
                "            font-weight: 600;\n" +
                "            margin-bottom: 20px;\n" +
                "            color: #1f2937;\n" +
                "        }\n" +
                "        .features {\n" +
                "            margin: 30px 0;\n" +
                "        }\n" +
                "        .feature-item {\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            margin-bottom: 15px;\n" +
                "            background: #f9fafb;\n" +
                "            padding: 15px;\n" +
                "            border-radius: 8px;\n" +
                "            border-left: 4px solid #2563eb;\n" +
                "        }\n" +
                "        .feature-icon {\n" +
                "            font-size: 1.5rem;\n" +
                "            margin-right: 15px;\n" +
                "            color: #2563eb;\n" +
                "        }\n" +
                "        .feature-text {\n" +
                "            color: #6b7280;\n" +
                "        }\n" +
                "        .cta-button {\n" +
                "            display: inline-block;\n" +
                "            background: linear-gradient(135deg, #2563eb 0%, #1e40af 100%);\n" +
                "            color: white;\n" +
                "            padding: 14px 35px;\n" +
                "            text-decoration: none;\n" +
                "            border-radius: 8px;\n" +
                "            font-weight: 600;\n" +
                "            margin-top: 20px;\n" +
                "            text-align: center;\n" +
                "        }\n" +
                "        .cta-button:hover {\n" +
                "            opacity: 0.9;\n" +
                "        }\n" +
                "        .credentials {\n" +
                "            background: #dbeafe;\n" +
                "            border: 1px solid #bfdbfe;\n" +
                "            border-radius: 8px;\n" +
                "            padding: 15px;\n" +
                "            margin: 20px 0;\n" +
                "            color: #1e40af;\n" +
                "        }\n" +
                "        .credentials h4 {\n" +
                "            margin: 0 0 10px 0;\n" +
                "            color: #1e40af;\n" +
                "        }\n" +
                "        .credentials p {\n" +
                "            margin: 5px 0;\n" +
                "            font-family: 'Courier New', monospace;\n" +
                "        }\n" +
                "        .footer {\n" +
                "            background: #1f2937;\n" +
                "            color: white;\n" +
                "            text-align: center;\n" +
                "            padding: 20px;\n" +
                "            font-size: 0.9rem;\n" +
                "        }\n" +
                "        .footer a {\n" +
                "            color: #2563eb;\n" +
                "            text-decoration: none;\n" +
                "        }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"container\">\n" +
                "        <div class=\"header\">\n" +
                "            <div class=\"header-icon\">🎬</div>\n" +
                "            <h1>Welcome to CineVista!</h1>\n" +
                "            <p>Your Ultimate Movie Booking Destination</p>\n" +
                "        </div>\n" +
                "        <div class=\"content\">\n" +
                "            <div class=\"greeting\">Hi " + fullName + " 👋</div>\n" +
                "            <p>Thank you for joining CineVista! We're thrilled to have you as part of our movie-loving community. Get ready to experience the best cinema booking platform.</p>\n" +
                "\n" +
                "            <div class=\"credentials\">\n" +
                "                <h4>📋 Your Account Details</h4>\n" +
                "                <p><strong>Username:</strong> " + username + "</p>\n" +
                "                <p><strong>Email:</strong> " + userEmail + "</p>\n" +
                "            </div>\n" +
                "\n" +
                "            <div class=\"features\">\n" +
                "                <h3 style=\"color: #1f2937; margin-bottom: 15px;\">✨ What You Can Do Now:</h3>\n" +
                "                <div class=\"feature-item\">\n" +
                "                    <div class=\"feature-icon\">🎥</div>\n" +
                "                    <div class=\"feature-text\">\n" +
                "                        <strong>Browse Latest Movies</strong> - Discover new releases and popular movies\n" +
                "                    </div>\n" +
                "                </div>\n" +
                "                <div class=\"feature-item\">\n" +
                "                    <div class=\"feature-icon\">🎫</div>\n" +
                "                    <div class=\"feature-text\">\n" +
                "                        <strong>Book Tickets</strong> - Choose your favorite seats and showtimes\n" +
                "                    </div>\n" +
                "                </div>\n" +
                "                <div class=\"feature-item\">\n" +
                "                    <div class=\"feature-icon\">💳</div>\n" +
                "                    <div class=\"feature-text\">\n" +
                "                        <strong>Secure Payments</strong> - Multiple payment options for your convenience\n" +
                "                    </div>\n" +
                "                </div>\n" +
                "                <div class=\"feature-item\">\n" +
                "                    <div class=\"feature-icon\">🎁</div>\n" +
                "                    <div class=\"feature-text\">\n" +
                "                        <strong>Exclusive Offers</strong> - Enjoy special discounts and promotions\n" +
                "                    </div>\n" +
                "                </div>\n" +
                "                <div class=\"feature-item\">\n" +
                "                    <div class=\"feature-icon\">📱</div>\n" +
                "                    <div class=\"feature-text\">\n" +
                "                        <strong>E-Tickets</strong> - Get instant digital tickets delivered to your email\n" +
                "                    </div>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "\n" +
                "            <p style=\"text-align: center; margin-top: 30px;\">\n" +
                "                <a href=\"" + appUrl + "/client/movies\" class=\"cta-button\">🎬 Start Booking Now</a>\n" +
                "            </p>\n" +
                "\n" +
                "            <div style=\"background: #fff3cd; border-left: 4px solid #f59e0b; padding: 15px; border-radius: 8px; margin-top: 20px;\">\n" +
                "                <strong style=\"color: #92400e;\">💡 Pro Tip:</strong>\n" +
                "                <p style=\"color: #92400e; margin: 5px 0 0 0;\">Check our promotions page for exclusive welcome offers and discount codes!</p>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "        <div class=\"footer\">\n" +
                "            <p>© 2025 CineVista. All rights reserved.</p>\n" +
                "            <p>Questions? <a href=\"" + appUrl + "/contact\">Contact us</a></p>\n" +
                "            <p style=\"margin-top: 10px; opacity: 0.8;\">This is an automated email. Please do not reply to this message.</p>\n" +
                "        </div>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";
    }

    /**
     * Send password reset email
     */
    public void sendPasswordResetEmail(String userEmail, String username, String resetLink) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, senderName);
            helper.setTo(userEmail);
            helper.setSubject("🔐 CineVista - Password Reset Request");

            String htmlContent = "<!DOCTYPE html>\n" +
                    "<html>\n" +
                    "<head>\n" +
                    "    <style>\n" +
                    "        body { font-family: 'Poppins', Arial, sans-serif; background-color: #f9fafb; color: #1f2937; }\n" +
                    "        .container { max-width: 600px; margin: 0 auto; background-color: #ffffff; border: 1px solid #e5e7eb; border-radius: 12px; }\n" +
                    "        .header { background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%); color: white; padding: 40px 20px; text-align: center; }\n" +
                    "        .content { padding: 40px; }\n" +
                    "        .cta-button { display: inline-block; background: #ef4444; color: white; padding: 14px 35px; text-decoration: none; border-radius: 8px; font-weight: 600; }\n" +
                    "        .footer { background: #1f2937; color: white; text-align: center; padding: 20px; }\n" +
                    "    </style>\n" +
                    "</head>\n" +
                    "<body>\n" +
                    "    <div class=\"container\">\n" +
                    "        <div class=\"header\">\n" +
                    "            <h1>Password Reset Request</h1>\n" +
                    "        </div>\n" +
                    "        <div class=\"content\">\n" +
                    "            <p>Hi " + username + ",</p>\n" +
                    "            <p>We received a request to reset your CineVista password. Click the button below to set a new password.</p>\n" +
                    "            <p><a href=\"" + resetLink + "\" class=\"cta-button\">Reset Password</a></p>\n" +
                    "            <p style=\"color: #6b7280;\">This link will expire in 24 hours for security reasons.</p>\n" +
                    "            <p style=\"color: #6b7280;\">If you didn't request this, please ignore this email.</p>\n" +
                    "        </div>\n" +
                    "        <div class=\"footer\">\n" +
                    "            <p>© 2025 CineVista. All rights reserved.</p>\n" +
                    "        </div>\n" +
                    "    </div>\n" +
                    "</body>\n" +
                    "</html>";

            helper.setText(htmlContent, true);
            mailSender.send(message);
            System.out.println("✅ Password reset email sent to: " + userEmail);
        } catch (MessagingException | UnsupportedEncodingException e) {
            System.err.println("❌ Error sending password reset email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Send booking confirmation email
     */
    public void sendBookingConfirmationEmail(String userEmail, String username, String bookingReference, String movieTitle, String showtime) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, senderName);
            helper.setTo(userEmail);
            helper.setSubject("🎫 CineVista - Your Booking Confirmation #" + bookingReference);

            String htmlContent = "<!DOCTYPE html>\n" +
                    "<html>\n" +
                    "<head>\n" +
                    "    <style>\n" +
                    "        body { font-family: 'Poppins', Arial, sans-serif; background-color: #f9fafb; color: #1f2937; }\n" +
                    "        .container { max-width: 600px; margin: 0 auto; background-color: #ffffff; border: 1px solid #e5e7eb; border-radius: 12px; }\n" +
                    "        .header { background: linear-gradient(135deg, #10b981 0%, #059669 100%); color: white; padding: 40px 20px; text-align: center; }\n" +
                    "        .content { padding: 40px; }\n" +
                    "        .booking-info { background: #f9fafb; border: 1px solid #e5e7eb; border-radius: 8px; padding: 20px; margin: 20px 0; }\n" +
                    "        .info-row { display: flex; justify-content: space-between; padding: 10px 0; border-bottom: 1px solid #e5e7eb; }\n" +
                    "        .footer { background: #1f2937; color: white; text-align: center; padding: 20px; }\n" +
                    "    </style>\n" +
                    "</head>\n" +
                    "<body>\n" +
                    "    <div class=\"container\">\n" +
                    "        <div class=\"header\">\n" +
                    "            <h1>🎉 Booking Confirmed!</h1>\n" +
                    "        </div>\n" +
                    "        <div class=\"content\">\n" +
                    "            <p>Hi " + username + ",</p>\n" +
                    "            <p>Your movie booking has been successfully confirmed!</p>\n" +
                    "            <div class=\"booking-info\">\n" +
                    "                <div class=\"info-row\">\n" +
                    "                    <span><strong>Booking Reference:</strong></span>\n" +
                    "                    <span>" + bookingReference + "</span>\n" +
                    "                </div>\n" +
                    "                <div class=\"info-row\">\n" +
                    "                    <span><strong>Movie:</strong></span>\n" +
                    "                    <span>" + movieTitle + "</span>\n" +
                    "                </div>\n" +
                    "                <div class=\"info-row\">\n" +
                    "                    <span><strong>Showtime:</strong></span>\n" +
                    "                    <span>" + showtime + "</span>\n" +
                    "                </div>\n" +
                    "            </div>\n" +
                    "            <p style=\"color: #6b7280;\">Please show this booking reference at the theater. Your e-ticket is also available in your account.</p>\n" +
                    "        </div>\n" +
                    "        <div class=\"footer\">\n" +
                    "            <p>© 2025 CineVista. All rights reserved.</p>\n" +
                    "        </div>\n" +
                    "    </div>\n" +
                    "</body>\n" +
                    "</html>";

            helper.setText(htmlContent, true);
            mailSender.send(message);
            System.out.println("✅ Booking confirmation email sent to: " + userEmail);
        } catch (MessagingException | UnsupportedEncodingException e) {
            System.err.println("❌ Error sending booking confirmation email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Send coupon notification email to a user
     */
    public void sendCouponNotificationEmail(String userEmail, String username, String couponCode, String description, 
                                           String discountType, String discountValue, String validFrom, String validUntil) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, senderName);
            helper.setTo(userEmail);
            helper.setSubject("🎁 CineVista - Exclusive Coupon: " + couponCode + " Just For You!");

            String discountDisplay = "PERCENTAGE".equals(discountType) ? discountValue + "%" : "LKR " + discountValue;
            
            String htmlContent = "<!DOCTYPE html>\n" +
                    "<html>\n" +
                    "<head>\n" +
                    "    <style>\n" +
                    "        body { font-family: 'Poppins', Arial, sans-serif; background-color: #f9fafb; color: #1f2937; }\n" +
                    "        .container { max-width: 600px; margin: 0 auto; background-color: #ffffff; border: 1px solid #e5e7eb; border-radius: 12px; overflow: hidden; }\n" +
                    "        .header { background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%); color: white; padding: 40px 20px; text-align: center; }\n" +
                    "        .header h1 { font-size: 2.5rem; margin: 0; font-weight: 700; }\n" +
                    "        .header p { margin: 10px 0 0 0; font-size: 1.1rem; opacity: 0.95; }\n" +
                    "        .content { padding: 40px; }\n" +
                    "        .coupon-info { background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%); border: 3px dashed #f59e0b; border-radius: 12px; padding: 25px; text-align: center; margin: 25px 0; }\n" +
                    "        .coupon-code { font-size: 2rem; font-weight: 700; color: #b45309; font-family: 'Courier New', monospace; letter-spacing: 2px; margin: 10px 0; }\n" +
                    "        .discount-badge { background: #ef4444; color: white; padding: 10px 15px; border-radius: 8px; display: inline-block; font-weight: 700; font-size: 1.2rem; }\n" +
                    "        .info-row { display: flex; justify-content: space-between; padding: 12px 0; border-bottom: 1px solid #e5e7eb; }\n" +
                    "        .info-label { font-weight: 600; color: #6b7280; }\n" +
                    "        .info-value { color: #1f2937; font-weight: 500; }\n" +
                    "        .validity { background: #dcfce7; border-left: 4px solid #22c55e; padding: 15px; border-radius: 8px; margin: 20px 0; }\n" +
                    "        .cta-button { display: inline-block; background: #2563eb; color: white; padding: 14px 35px; text-decoration: none; border-radius: 8px; font-weight: 600; margin-top: 20px; }\n" +
                    "        .cta-button:hover { background: #1d4ed8; }\n" +
                    "        .footer { background: #1f2937; color: white; text-align: center; padding: 20px; font-size: 0.9rem; }\n" +
                    "    </style>\n" +
                    "</head>\n" +
                    "<body>\n" +
                    "    <div class=\"container\">\n" +
                    "        <!-- Header -->\n" +
                    "        <div class=\"header\">\n" +
                    "            <h1>🎁 Special Offer!</h1>\n" +
                    "            <p>Exclusive coupon just for you</p>\n" +
                    "        </div>\n" +
                    "\n" +
                    "        <!-- Content -->\n" +
                    "        <div class=\"content\">\n" +
                    "            <h2 style=\"margin-top: 0; color: #1f2937;\">Hi " + username + "! 👋</h2>\n" +
                    "            <p style=\"color: #6b7280; font-size: 1.05rem; line-height: 1.6;\">\n" +
                    "                We've got something special for you! Enjoy amazing savings on your next movie booking with our exclusive coupon.\n" +
                    "            </p>\n" +
                    "\n" +
                    "            <!-- Coupon Display -->\n" +
                    "            <div class=\"coupon-info\">\n" +
                    "                <p style=\"margin: 0 0 10px 0; color: #92400e; font-weight: 600; text-transform: uppercase; font-size: 0.9rem;\">Your Coupon Code</p>\n" +
                    "                <div class=\"coupon-code\">" + couponCode + "</div>\n" +
                    "                <p style=\"margin: 15px 0 0 0; color: #b45309; font-weight: 500;\">Copy and use at checkout</p>\n" +
                    "            </div>\n" +
                    "\n" +
                    "            <!-- Discount Details -->\n" +
                    "            <div style=\"background: #f9fafb; border: 1px solid #e5e7eb; border-radius: 8px; padding: 20px; margin: 20px 0;\">\n" +
                    "                <div class=\"info-row\">\n" +
                    "                    <span class=\"info-label\">💰 Discount:</span>\n" +
                    "                    <span class=\"discount-badge\">" + discountDisplay + "</span>\n" +
                    "                </div>\n" +
                    "                <div class=\"info-row\">\n" +
                    "                    <span class=\"info-label\">📝 Description:</span>\n" +
                    "                    <span class=\"info-value\">" + (description != null && !description.isEmpty() ? description : "Special discount coupon") + "</span>\n" +
                    "                </div>\n" +
                    "                <div class=\"info-row\" style=\"border-bottom: none;\">\n" +
                    "                    <span class=\"info-label\">📅 Type:</span>\n" +
                    "                    <span class=\"info-value\">" + ("PERCENTAGE".equals(discountType) ? "Percentage Off" : "Fixed Amount") + "</span>\n" +
                    "                </div>\n" +
                    "            </div>\n" +
                    "\n" +
                    "            <!-- Validity Period -->\n" +
                    "            <div class=\"validity\">\n" +
                    "                <strong style=\"color: #15803d;\">⏰ Valid Period:</strong><br>\n" +
                    "                <span style=\"color: #166534;\">From: " + validFrom + " to " + validUntil + "</span>\n" +
                    "            </div>\n" +
                    "\n" +
                    "            <p style=\"color: #6b7280; font-size: 0.95rem; margin-top: 20px;\">\n" +
                    "                Don't miss out! Book your tickets now and enjoy this exclusive discount. The offer is valid only during the mentioned period.\n" +
                    "            </p>\n" +
                    "\n" +
                    "            <center>\n" +
                    "                <a href=\"http://localhost:8080/movies\" class=\"cta-button\">🎬 Browse Movies Now</a>\n" +
                    "            </center>\n" +
                    "        </div>\n" +
                    "\n" +
                    "        <!-- Footer -->\n" +
                    "        <div class=\"footer\">\n" +
                    "            <p style=\"margin: 0 0 8px 0;\">© 2025 CineVista - Your Ultimate Movie Booking Destination</p>\n" +
                    "            <p style=\"margin: 0; font-size: 0.8rem; opacity: 0.8;\">Questions? Contact us for more information</p>\n" +
                    "        </div>\n" +
                    "    </div>\n" +
                    "</body>\n" +
                    "</html>";

            helper.setText(htmlContent, true);
            mailSender.send(message);
            System.out.println("✅ Coupon notification email sent to: " + userEmail);
        } catch (MessagingException | UnsupportedEncodingException e) {
            System.err.println("❌ Error sending coupon notification email: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
