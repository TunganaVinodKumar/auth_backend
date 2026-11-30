package com.auth.backend.controller;

import com.auth.backend.dto.AuthResponse;
import com.auth.backend.dto.LoginRequest;
import com.auth.backend.dto.RegisterRequest;
import com.auth.backend.entity.User;
import com.auth.backend.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:3000"})
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // 1. REGISTER API: POST http://localhost:8080/api/auth/register
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registerUser(@RequestBody RegisterRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity.badRequest().body(
                    new AuthResponse(false, "Username is already taken!")
            );
        }

        // Create new User entity and persist in PostgreSQL
        User user = new User(
                request.getFullName(),
                request.getUsername(),
                request.getPassword(), // Stores password
                request.getRole()
        );

        userRepository.save(user);

        return ResponseEntity.ok(
                new AuthResponse(true, "User registered successfully!", user.getUsername(), user.getRole())
        );
    }

    // 2. LOGIN API: POST http://localhost:8080/api/auth/login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginUser(@RequestBody LoginRequest request) {
        Optional<User> userOptional = userRepository.findByUsername(request.getUsername());

        // Check if user exists and password matches
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if (user.getPassword().equals(request.getPassword())) {
                return ResponseEntity.ok(
                        new AuthResponse(true, "Login successful!", user.getUsername(), user.getRole())
                );
            }
        }

        return ResponseEntity.badRequest().body(
                new AuthResponse(false, "Invalid username or password!")
        );
    }
}
