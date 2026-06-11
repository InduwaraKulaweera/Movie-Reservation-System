package com.moviesystem.controller;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.moviesystem.model.DiscountCoupon;
import com.moviesystem.model.User;
import com.moviesystem.service.DiscountCouponService;
import com.moviesystem.service.EmailService;
import com.moviesystem.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/marketing-manager")
public class MarketingManagerController {

    @Autowired
    private DiscountCouponService discountCouponService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserService userService;

    private boolean isMarketingManager(HttpSession session) {
        Boolean isAdmin = (Boolean) session.getAttribute("isAdmin");
        String role = (String) session.getAttribute("adminRole");
        return isAdmin != null && isAdmin && "MARKETING_MANAGER".equals(role);
    }

    @GetMapping("")
    public String showDashboard(HttpSession session, Model model) {
        if (!isMarketingManager(session)) {
            return "redirect:/admin/login";
        }
        model.addAttribute("totalCoupons", discountCouponService.getAllCoupons().size());
        model.addAttribute("activeCoupons", discountCouponService.getActiveCoupons().size());
        model.addAttribute("validCoupons", discountCouponService.getValidCoupons().size());
        model.addAttribute("expiredCoupons", discountCouponService.getExpiredCoupons().size());
        return "admin/marketing_manager/dashboard";
    }

    @GetMapping("/coupons")
    public String viewAllCoupons(HttpSession session, Model model) {
        if (!isMarketingManager(session)) {
            return "redirect:/admin/login";
        }
        model.addAttribute("coupons", discountCouponService.getAllCoupons());
        return "admin/marketing_manager/coupons";
    }

    @GetMapping("/coupons/create")
    public String showCreateCouponForm(HttpSession session, Model model) {
        if (!isMarketingManager(session)) {
            return "redirect:/admin/login";
        }
        model.addAttribute("coupon", new DiscountCoupon());
        model.addAttribute("discountTypes", DiscountCoupon.DiscountType.values());
        return "admin/marketing_manager/create-coupon";
    }

    @PostMapping("/coupons/create")
    public String createCoupon(@Valid @ModelAttribute DiscountCoupon coupon,
            BindingResult bindingResult,
            @RequestParam(name = "sendNotification", required = false) Boolean sendNotification,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!isMarketingManager(session)) {
            return "redirect:/admin/login";
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("discountTypes", DiscountCoupon.DiscountType.values());
            return "admin/marketing_manager/create-coupon";
        }
        try {
            if (coupon.getValidUntil().isBefore(coupon.getValidFrom())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Valid until date must be after valid from date");
                return "redirect:/admin/marketing-manager/coupons/create";
            }
            discountCouponService.createCoupon(coupon);
            if (sendNotification != null && sendNotification) {
                sendNotificationEmails(coupon, redirectAttributes);
            } else {
                redirectAttributes.addFlashAttribute("successMessage", "Coupon created successfully!");
            }
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/marketing-manager/coupons/create";
        }
        return "redirect:/admin/marketing-manager/coupons";
    }

    private void sendNotificationEmails(DiscountCoupon coupon, RedirectAttributes redirectAttributes) {
        try {
            List<User> allUsers = userService.getAllUsers();
            for (User user : allUsers) {
                try {
                    emailService.sendCouponNotificationEmail(user.getEmail(), user.getUsername(), coupon.getCouponCode(),
                            coupon.getDescription(), coupon.getDiscountType().name(), coupon.getDiscountValue().toString(),
                            coupon.getValidFrom().toString(), coupon.getValidUntil().toString());
                } catch (Exception e) {
                    System.err.println("Could not send email to " + user.getEmail());
                }
            }
            redirectAttributes.addFlashAttribute("successMessage", "Coupon created and emails sent!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("successMessage", "Coupon created but email sending failed!");
        }
    }

    @GetMapping("/coupons/edit/{id}")
    public String showEditCouponForm(@PathVariable Long id, HttpSession session, Model model,
            RedirectAttributes redirectAttributes) {
        if (!isMarketingManager(session)) {
            return "redirect:/admin/login";
        }
        Optional<DiscountCoupon> couponOpt = discountCouponService.getCouponById(id);
        if (couponOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Coupon not found!");
            return "redirect:/admin/marketing-manager/coupons";
        }
        model.addAttribute("coupon", couponOpt.get());
        model.addAttribute("discountTypes", DiscountCoupon.DiscountType.values());
        return "admin/marketing_manager/edit-coupon";
    }

    @PostMapping("/coupons/update/{id}")
    public String updateCoupon(@PathVariable Long id, @ModelAttribute DiscountCoupon coupon, BindingResult bindingResult,
            HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!isMarketingManager(session)) {
            return "redirect:/admin/login";
        }
        Optional<DiscountCoupon> originalOpt = discountCouponService.getCouponById(id);
        if (originalOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Coupon not found!");
            return "redirect:/admin/marketing-manager/coupons";
        }
        try {
            discountCouponService.updateCoupon(id, coupon);
            redirectAttributes.addFlashAttribute("successMessage", "Coupon updated successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating coupon!");
            return "redirect:/admin/marketing-manager/coupons/edit/" + id;
        }
        return "redirect:/admin/marketing-manager/coupons";
    }

    @PostMapping("/coupons/delete/{id}")
    public String deleteCoupon(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isMarketingManager(session)) {
            return "redirect:/admin/login";
        }
        try {
            discountCouponService.deleteCoupon(id);
            redirectAttributes.addFlashAttribute("successMessage", "Coupon deleted successfully!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/marketing-manager/coupons";
    }

    @GetMapping("/coupons/view/{id}")
    public String viewCoupon(@PathVariable Long id, HttpSession session, Model model,
            RedirectAttributes redirectAttributes) {
        if (!isMarketingManager(session)) {
            return "redirect:/admin/login";
        }
        Optional<DiscountCoupon> couponOpt = discountCouponService.getCouponById(id);
        if (couponOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Coupon not found!");
            return "redirect:/admin/marketing-manager/coupons";
        }
        model.addAttribute("coupon", couponOpt.get());
        return "admin/marketing_manager/view-coupon";
    }

    @PostMapping("/coupons/toggle/{id}")
    public String toggleCouponStatus(@PathVariable Long id, HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isMarketingManager(session)) {
            return "redirect:/admin/login";
        }
        try {
            Optional<DiscountCoupon> couponOpt = discountCouponService.getCouponById(id);
            if (couponOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Coupon not found!");
                return "redirect:/admin/marketing-manager/coupons";
            }
            DiscountCoupon coupon = couponOpt.get();
            coupon.setActive(!coupon.isActive());
            DiscountCoupon updatedCoupon = new DiscountCoupon();
            updatedCoupon.setActive(coupon.isActive());
            discountCouponService.updateCoupon(id, updatedCoupon);
            redirectAttributes.addFlashAttribute("successMessage", "Coupon status updated!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/marketing-manager/coupons";
    }
}
