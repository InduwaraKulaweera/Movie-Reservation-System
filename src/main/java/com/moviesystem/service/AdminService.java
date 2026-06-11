package com.moviesystem.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.moviesystem.model.User;
import com.moviesystem.repository.UserRepository;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;


    public long getTotalUsers() {
        return userRepository.count();
    }

    public long getTotalReservations() {
        // Placeholder - implement when reservation entity is created
        return 0;
    }

    public long getTodayReservations() {
        // Placeholder - implement when reservation entity is created
        return 0;
    }

    public double getTotalRevenue() {
        // Placeholder - implement when payment system is added
        return 0.0;
    }

    public List<User> getRecentUsers() {
        return userRepository.findAll(PageRequest.of(0, 5)).getContent();
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
