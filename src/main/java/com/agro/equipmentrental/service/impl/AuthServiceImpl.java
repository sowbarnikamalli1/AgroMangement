package com.agro.equipmentrental.service.impl;

import com.agro.equipmentrental.entity.User;
import com.agro.equipmentrental.repository.UserRepository;
import com.agro.equipmentrental.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public User register(User user) {
        // Simple registration — you can add encryption later.
        return userRepository.save(user);
    }

    @Override
    public Optional<User> login(String email, String password) {
        // Find user and check password
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isPresent() && user.get().getPassword().equals(password)) {
            return user;
        }
        return Optional.empty();
    }
}
