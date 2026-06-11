package com.moviesystem.service;

import com.moviesystem.model.User;
import com.moviesystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    
    @Autowired
    private EmailService emailService;
    
    public User registerUser(User user) {
        // Check if username or email already exists
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists!");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists!");
        }
        if (userRepository.existsByPhoneNumber(user.getPhoneNumber())) {
            throw new RuntimeException("Phone number already exists!");
        }
        
        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // Save user to database
        User savedUser = userRepository.save(user);
        
        System.out.println("User registered successfully: " + savedUser.getUsername());
        
        // Send welcome email asynchronously
        try {
            emailService.sendWelcomeEmail(savedUser.getEmail(), savedUser.getUsername(), savedUser.getFullName());
        } catch (Exception e) {
            System.err.println("⚠️ Warning: Could not send welcome email, but registration was successful: " + e.getMessage());
        }
        
        return savedUser;
    }
    
    public Optional<User> loginUser(String username, String password) {
        System.out.println("🔍 Login attempt for username: " + username);
        Optional<User> user = userRepository.findByUsername(username);
        
        if (user.isEmpty()) {
            System.out.println("❌ User not found: " + username);
            return Optional.empty();
        }
        
        System.out.println("✅ User found: " + username);
        System.out.println("🔑 Testing password match...");
        
        boolean passwordMatch = passwordEncoder.matches(password, user.get().getPassword());
        System.out.println("🔐 Password match result: " + passwordMatch);
        
        if (passwordMatch) {
            System.out.println("✅ Login successful for: " + username);
            return user;
        } else {
            System.out.println("❌ Password mismatch for: " + username);
            return Optional.empty();
        }
    }
    
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public User updateUser(Long id, User userDetails) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Check if username is being changed and if it's already taken by another user
        if (!user.getUsername().equals(userDetails.getUsername())) {
            if (userRepository.existsByUsername(userDetails.getUsername())) {
                throw new RuntimeException("Username already exists!");
            }
            user.setUsername(userDetails.getUsername());
        }
        
        // Check if email is being changed and if it's already taken by another user
        if (!user.getEmail().equals(userDetails.getEmail())) {
            if (userRepository.existsByEmail(userDetails.getEmail())) {
                throw new RuntimeException("Email already exists!");
            }
            user.setEmail(userDetails.getEmail());
        }
        
        // Check if phone number is being changed and if it's already taken by another user
        if (!user.getPhoneNumber().equals(userDetails.getPhoneNumber())) {
            if (userRepository.existsByPhoneNumber(userDetails.getPhoneNumber())) {
                throw new RuntimeException("Phone number already exists!");
            }
            user.setPhoneNumber(userDetails.getPhoneNumber());
        }
        
        // Update full name
        user.setFullName(userDetails.getFullName());
        
        // Update password if it's different (check if it's already encoded)
        if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
            // Only encode if it's a new password (not already BCrypt encoded)
            if (!userDetails.getPassword().startsWith("$2a$") && 
                !userDetails.getPassword().startsWith("$2b$") && 
                !userDetails.getPassword().startsWith("$2y$")) {
                user.setPassword(passwordEncoder.encode(userDetails.getPassword()));
            } else {
                user.setPassword(userDetails.getPassword());
            }
        }
        
        // Update status if provided (admin functionality)
        if (userDetails.getStatus() != null) {
            user.setStatus(userDetails.getStatus());
        }
        
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public long countTotalUsers() {
        return userRepository.count();
    }

    public long countActiveUsers() {
        return userRepository.countByStatus(User.UserStatus.ACTIVE);
    }

    public long countInactiveUsers() {
        return userRepository.countByStatus(User.UserStatus.INACTIVE);
    }
}
