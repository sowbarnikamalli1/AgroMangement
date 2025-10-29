package com.agro.equipmentrental.controller;

import com.agro.equipmentrental.entity.User;
import com.agro.equipmentrental.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;


@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserRepository userRepository;


    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(" Email already registered!");
        }
        User saved = userRepository.save(user);
        return ResponseEntity.ok("✅ Registered successfully as " + saved.getRole());
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        Optional<User> userOpt = userRepository.findByEmail(loginRequest.getEmail());

        if (userOpt.isEmpty() ||
                !userOpt.get().getPassword().equals(loginRequest.getPassword())) {
            return ResponseEntity.badRequest().body(" Invalid email or password!");
        }

        return ResponseEntity.ok("✅ Welcome " + userOpt.get().getName() + " (" + userOpt.get().getRole() + ")");
    }
}
