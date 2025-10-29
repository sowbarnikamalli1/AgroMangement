package com.agro.equipmentrental.service;

import com.agro.equipmentrental.entity.User;
import java.util.Optional;


public interface AuthService {


    User register(User user);


    Optional<User> login(String email, String password);
}
