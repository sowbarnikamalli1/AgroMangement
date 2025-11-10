package com.agro.equipmentrental.controller;

import com.agro.equipmentrental.entity.User;
import com.agro.equipmentrental.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserRepository userRepository;
,
    // ✅ REGISTER USER
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {

        Map<String, Object> response = new HashMap<>();

        // --- Basic validation ---
        if (user.getName() == null || user.getEmail() == null || user.getPassword() == null || user.getRole() == null) {
            response.put("status", "error");
            response.put("message", " Missing required fields!");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // --- Check if email exists ---
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            response.put("status", "error");
            response.put("message", " Email already registered!");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // --- Save user ---
        User savedUser = userRepository.save(user);

        response.put("status", "success");
        response.put("message", " Registered successfully as " + savedUser.getRole());
        response.put("user", savedUser);

        return ResponseEntity.ok(response);
    }

    // ✅ LOGIN USER
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {

        Map<String, Object> response = new HashMap<>();

        // --- Validate input ---
        if (loginRequest.getEmail() == null || loginRequest.getPassword() == null) {
            response.put("status", "error");
            response.put("message", " Email and password are required!");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        Optional<User> userOpt = userRepository.findByEmail(loginRequest.getEmail());

        if (userOpt.isEmpty()) {
            response.put("status", "error");
            response.put("message", " User not found!");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        User user = userOpt.get();

        if (!user.getPassword().equals(loginRequest.getPassword())) {
            response.put("status", "error");
            response.put("message", "Invalid password!");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // --- Login success ---
        response.put("status", "success");
        response.put("message", "Welcome " + user.getName() + " (" + user.getRole() + ")");
        response.put("user", user);

        return ResponseEntity.ok(response);
    }
}
