package com.agro.equipmentrental.service;

import com.agro.equipmentrental.entity.User;
import java.util.List;
import java.util.Optional;


public interface UserService {
    List<User> getAllUsers();
    Optional<User> getUserById(Long id);
    void deleteUser(Long id);
}
