package com.agro.equipmentrental.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "index"; // Loads templates/index.html
    }

    @GetMapping("/login")
    public String login() {
        return "login"; // Loads templates/login.html
    }

    @GetMapping("/register")
    public String register() {
        return "register"; // Loads templates/register.html
    }

    @GetMapping("/equipment")
    public String equipment() {
        return "equipment"; // Loads templates/equipment.html
    }

    @GetMapping("/booking")
    public String booking() {
        return "booking"; // Loads templates/booking.html
    }

    @GetMapping("/feedback")
    public String feedback() {
        return "feedback"; // Loads templates/feedback.html
    }

    @GetMapping("/dashboard-farmer")
    public String farmerDashboard() {
        return "dashboard-farmer"; // Loads templates/dashboard-farmer.html
    }

    @GetMapping("/dashboard-owner")
    public String ownerDashboard() {
        return "dashboard-owner"; // Loads templates/dashboard-owner.html
    }
}
