package com.example.EFEMS.controller;

import com.example.EFEMS.entity.User;
import com.example.EFEMS.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired(required = false)
    private PasswordEncoder passwordEncoder;

    // --- LOGIN ENDPOINT ---
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginData) {
        String email = loginData.get("email");
        String password = loginData.get("password");

        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isPresent()) {
            User user = userOptional.get();

            boolean matches = password.equals(user.getPassword()) ||
                    (passwordEncoder != null && passwordEncoder.matches(password, user.getPassword()));

            if (matches) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Login successful!");
                response.put("userId", user.getId());
                response.put("fullName", user.getFullName());
                response.put("email", user.getEmail());
                response.put("role", user.getRole() != null ? user.getRole().getName() : "ROLE_EMPLOYEE");

                return ResponseEntity.ok(response);
            }
        }

        return ResponseEntity.status(401).body("Invalid Email or Password");
    }

    // --- NEW USER REGISTER ENDPOINT ---
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User newUser) {
        // Check if email already exists
        if (userRepository.findByEmail(newUser.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Error: Email is already registered!");
        }

        // Encrypt password if encoder is present
        if (passwordEncoder != null) {
            newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
        }

        User savedUser = userRepository.save(newUser);
        return ResponseEntity.ok(savedUser);
    }
}