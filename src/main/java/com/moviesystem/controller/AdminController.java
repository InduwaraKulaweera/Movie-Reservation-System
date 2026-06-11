package com.moviesystem.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.moviesystem.model.User;
import com.moviesystem.service.AdminService;
import com.moviesystem.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserService userService;


    // Admin login credentials map
    private boolean validateAdmin(String username, String password) {
        if ("laym".equals(username) && ("laym123".equals(password) || "laym1".equals(password))) {
            return true;
        }
        if ("usem".equals(username) && "usem123".equals(password)) {
            return true;
        }
        if ("finm".equals(username) && "finm123".equals(password)) {
            return true;
        }
        return false;
    }

    private String getAdminRole(String username) {
        if ("laym".equals(username)) {
            return "THEATER_MANAGER";
        }
        if ("usem".equals(username)) {
            return "USER_MANAGER";
        }
        if ("finm".equals(username)) {
            return "MARKETING_MANAGER";
        }
        return null;
    }

    @PostMapping("/authenticate")
    public String authenticateAdmin(@RequestParam String username,
            @RequestParam String password,
            HttpSession session) {
        if (validateAdmin(username, password)) {
            String role = getAdminRole(username);
            session.setAttribute("isAdmin", true);
            session.setAttribute("adminRole", role);
            session.setAttribute("adminUsername", username);

            if ("THEATER_MANAGER".equals(role)) {
                return "redirect:/admin/theater-manager";
            } else if ("USER_MANAGER".equals(role)) {
                return "redirect:/admin/user-manager/dashboard";
            } else if ("MARKETING_MANAGER".equals(role)) {
                return "redirect:/admin/marketing-manager";
            }
        }

        return "redirect:/?error=invalid";
    }

    // Helper method to check admin role
    private boolean hasRole(HttpSession session, String requiredRole) {
        Boolean isAdmin = (Boolean) session.getAttribute("isAdmin");
        String userRole = (String) session.getAttribute("adminRole");
        return isAdmin != null && isAdmin && requiredRole.equals(userRole);
    }

    // Lot Manager Dashboard
    @GetMapping("/lot-manager/dashboard")
    public String lotManagerDashboard(HttpSession session, Model model) {
        if (!hasRole(session, "LOT_MANAGER")) {
            return "redirect:/admin/login";
        }
        // Redirect to the dedicated controller
        return "redirect:/admin/lot-manager";
    }

    // Reservation Manager Dashboard
    @GetMapping("/reservation-manager/dashboard")
    public String reservationManagerDashboard(HttpSession session, Model model) {
        if (!hasRole(session, "RESERVATION_MANAGER")) {
            return "redirect:/admin/login";
        }
        return "admin/reservation-manager/dashboard";
    }

    // Reservation Manager - Book for Client
    @GetMapping("/reservation-manager/reservations")
    public String reservationManagerBooking(HttpSession session, Model model) {
        if (!hasRole(session, "RESERVATION_MANAGER")) {
            return "redirect:/admin/login";
        }
        return "admin/reservation-manager/reservations";
    }

    // Reservation Manager - Manage Reservations
    @GetMapping("/reservation-manager/manage")
    public String reservationManagerManage(HttpSession session, Model model) {
        if (!hasRole(session, "RESERVATION_MANAGER")) {
            return "redirect:/admin/login";
        }
        return "admin/reservation-manager/manage";
    }

    // Default reservation manager route
    @GetMapping("/reservation-manager")
    public String reservationManager(HttpSession session) {
        if (!hasRole(session, "RESERVATION_MANAGER")) {
            return "redirect:/admin/login";
        }
        return "redirect:/admin/reservation-manager/dashboard";
    }

    // Marketing Manager Dashboard
    @GetMapping("/marketing-manager/dashboard")
    public String marketingManagerDashboard(HttpSession session, Model model) {
        if (!hasRole(session, "MARKETING_MANAGER")) {
            return "redirect:/admin/login";
        }
        // Redirect to the MarketingManagerController which populates the data
        return "redirect:/admin/marketing-manager";
    }

    // Vehicle Manager Dashboard
    @GetMapping("/vehicle-manager/dashboard")
    public String vehicleManagerDashboard(HttpSession session, Model model) {
        if (!hasRole(session, "VEHICLE_MANAGER")) {
            return "redirect:/admin/login";
        }
        return "admin/vehicle-manager/dashboard";
    }

    // User Management Admin Routes
    @GetMapping("/user-manager/dashboard")
    public String userManagerDashboard(HttpSession session, Model model) {
        if (!hasRole(session, "USER_MANAGER")) {
            return "redirect:/admin/login";
        }
        return "admin/user-manager/dashboard";
    }

    @GetMapping("/user-manager/users")
    public String userManagerUsers(HttpSession session, Model model) {
        if (!hasRole(session, "USER_MANAGER")) {
            return "redirect:/admin/login";
        }
        return "admin/user-manager/users";
    }

    @GetMapping("/user-manager")
    public String userManager(HttpSession session) {
        if (!hasRole(session, "USER_MANAGER")) {
            return "redirect:/admin/login";
        }
        return "redirect:/admin/user-manager/dashboard";
    }

    @GetMapping("/login")
    public String adminLogin() {
        return "redirect:/";  // Redirect to homepage which has the login form
    }

    // User Management API Endpoints
    @GetMapping("/user-manager/api/users")
    public ResponseEntity<List<User>> getAllUsers(HttpSession session) {
        if (!hasRole(session, "USER_MANAGER")) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/user-manager/api/users/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id, HttpSession session) {
        if (!hasRole(session, "USER_MANAGER")) {
            return ResponseEntity.status(401).build();
        }
        return userService.getUserById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/user-manager/api/users/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User userDetails, HttpSession session) {
        if (!hasRole(session, "USER_MANAGER")) {
            return ResponseEntity.status(401).build();
        }
        try {
            User updatedUser = userService.updateUser(id, userDetails);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/user-manager/api/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id, HttpSession session) {
        if (!hasRole(session, "USER_MANAGER")) {
            return ResponseEntity.status(401).build();
        }
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // User Manager Statistics API
    @GetMapping("/user-manager/api/users/stats")
    public ResponseEntity<java.util.Map<String, Long>> getUserStats(HttpSession session) {
        if (!hasRole(session, "USER_MANAGER")) {
            return ResponseEntity.status(401).build();
        }
        java.util.Map<String, Long> stats = new java.util.HashMap<>();
        stats.put("total", userService.countTotalUsers());
        stats.put("active", userService.countActiveUsers());
        stats.put("inactive", userService.countInactiveUsers());
        return ResponseEntity.ok(stats);
    }

    // User Manager Recent Activities API (simplified for now)
    @GetMapping("/user-manager/api/users/recent-activities")
    public ResponseEntity<List<java.util.Map<String, Object>>> getRecentActivities(HttpSession session) {
        if (!hasRole(session, "USER_MANAGER")) {
            return ResponseEntity.status(401).build();
        }
        // For now, return recent users as activities
        List<java.util.Map<String, Object>> activities = new java.util.ArrayList<>();
        List<User> recentUsers = userService.getAllUsers();
        
        int limit = Math.min(10, recentUsers.size());
        for (int i = 0; i < limit; i++) {
            User user = recentUsers.get(i);
            java.util.Map<String, Object> activity = new java.util.HashMap<>();
            activity.put("username", user.getUsername());
            activity.put("action", "User Registration");
            activity.put("date", new java.util.Date());
            activity.put("status", "success");
            activities.add(activity);
        }
        
        return ResponseEntity.ok(activities);
    }

    @PostMapping("/logout")
    public String adminLogout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/";
    }
    
    @GetMapping("/logout")
    public String adminLogoutGet(HttpSession session) {
        // Also handle GET requests for logout (redirect to POST)
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/";
    }


}
