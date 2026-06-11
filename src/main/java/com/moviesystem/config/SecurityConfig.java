package com.moviesystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/", "/login", "/register").permitAll() // Allow login and register
                .requestMatchers("/client/movies/**").permitAll() // Allow movie browsing
                .requestMatchers("/client/select-seats/**").permitAll() // Allow seat selection
                .requestMatchers("/client/payment/**").permitAll() // Allow payment page
                .requestMatchers("/client/booking-success/**").permitAll() // Allow success page
                .requestMatchers("/client/bookings/**").permitAll() // Allow bookings page
                .requestMatchers("/client/profile/**").permitAll() // Allow profile page
                .requestMatchers("/css/**", "/js/**", "/images/**").permitAll() // Static resources
                .anyRequest().permitAll()
            )
            .csrf(csrf -> csrf.disable())
            .formLogin(form -> form.disable()) // Disable default login page (using custom)
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .clearAuthentication(true)
                .permitAll()
            )
            .headers(headers -> headers
                .cacheControl(cache -> cache.disable()) // We handle cache control in our filter
            );

        return http.build();
    }
}
