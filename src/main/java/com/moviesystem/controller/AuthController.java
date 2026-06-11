package com.moviesystem.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import com.moviesystem.model.User;
import com.moviesystem.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String index() {
        return "client/index"; // Updated path for client-side
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String fullName,
            @RequestParam String phoneNumber,
            Model model) {
        try {
            User user = new User(username, email, password, fullName, phoneNumber);
            userService.registerUser(user);
            model.addAttribute("successMessage", "Registration successful! Please login.");
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
        }
        return "client/index"; // Updated path for client-side
    }

    @PostMapping("/login")
    public String loginUser(@RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        System.out.println("🎯 AuthController: Login POST request received");
        System.out.println("📝 Username: " + username);
        
        // Regular user login only
        Optional<User> user = userService.loginUser(username, password);

        if (user.isPresent()) {
            System.out.println("✅ AuthController: User authenticated, setting session attributes");
            session.setAttribute("loggedInUser", user.get());
            session.setAttribute("userId", user.get().getId());
            session.setAttribute("username", user.get().getUsername());
            session.setAttribute("isAdmin", false);
            
            System.out.println("🔄 AuthController: Redirecting to /client/movies");
            return "redirect:/client/movies";
        } else {
            System.out.println("❌ AuthController: Authentication failed, returning to index");
            model.addAttribute("errorMessage", "Invalid username or password!");
            return "client/index";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/";
        }
        model.addAttribute("user", loggedInUser);
        return "redirect:/client/movies"; // Redirect to movies page
    }

    @GetMapping("/client/dashboard")
    public String clientDashboard(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/";
        }
        model.addAttribute("user", loggedInUser);
        return "client/movies"; // Redirect to movies page instead
    }

    @GetMapping("/client/profile")
    public String profilePage(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/";
        }
        model.addAttribute("user", loggedInUser);
        return "client/profile";
    }

    // API endpoint to get current user profile
    @GetMapping("/api/user/profile")
    @ResponseBody
    public ResponseEntity<User> getUserProfile(HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(loggedInUser);
    }

    // API endpoint for client to update their own profile
    @PutMapping("/api/user/profile")
    @ResponseBody
    public ResponseEntity<User> updateClientProfile(@RequestBody User userDetails, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return ResponseEntity.status(401).build();
        }

        try {
            User updated = userService.updateUser(loggedInUser.getId(), userDetails);
            // update session user
            session.setAttribute("loggedInUser", updated);
            session.setAttribute("username", updated.getUsername());
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(400).build();
        }
    }

    @GetMapping("/client/new-reservation")
    public String newReservationPage(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/";
        }
        model.addAttribute("user", loggedInUser);
        return "client/new-reservation";
    }

    @GetMapping("/client/reservations")
    public String reservationsPage(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/";
        }
        model.addAttribute("user", loggedInUser);
        return "client/reservations";
    }

    @GetMapping("/client/support")
    public String supportPage(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/";
        }
        model.addAttribute("user", loggedInUser);
        return "client/support";
    }

    @GetMapping("/client/feedback")
    public String feedbackPage(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/";
        }
        model.addAttribute("user", loggedInUser);
        return "client/feedback";
    }

    // API endpoint for JSON-based registration
    @PostMapping("/api/register")
    @ResponseBody
    public ResponseEntity<?> registerUserAPI(@RequestBody User user) {
        try {
            User registeredUser = userService.registerUser(user);
            return ResponseEntity.ok(new RegisterResponse(true, "Registration successful! Please check your email for welcome message.", registeredUser.getId()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new RegisterResponse(false, e.getMessage(), null));
        }
    }

    // Helper class for registration response
    public static class RegisterResponse {
        public boolean success;
        public String message;
        public Long userId;

        public RegisterResponse(boolean success, String message, Long userId) {
            this.success = success;
            this.message = message;
            this.userId = userId;
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/";
    }
    
    @GetMapping("/logout")
    public String logoutGet(HttpSession session) {
        // Also handle GET requests for logout (redirect to POST)
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/";
    }
}
