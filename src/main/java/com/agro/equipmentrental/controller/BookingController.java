package com.agro.equipmentrental.controller;

import com.agro.equipmentrental.entity.Booking;
import com.agro.equipmentrental.entity.Equipment;
import com.agro.equipmentrental.entity.User;
import com.agro.equipmentrental.repository.BookingRepository;
import com.agro.equipmentrental.repository.EquipmentRepository;
import com.agro.equipmentrental.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    private final BookingRepository bookingRepository;
    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;

    public BookingController(BookingRepository bookingRepository, EquipmentRepository equipmentRepository, UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
    }


    @PostMapping("/create/{farmerId}/{equipmentId}")
    public ResponseEntity<?> createBooking(@PathVariable Long farmerId,
                                           @PathVariable Long equipmentId,
                                           @RequestBody Booking booking) {
        User farmer = userRepository.findById(farmerId).orElse(null);
        Equipment equipment = equipmentRepository.findById(equipmentId).orElse(null);

        if (farmer == null || equipment == null) {
            return ResponseEntity.badRequest().body("❌ Farmer or Equipment not found!");
        }

        booking.setFarmer(farmer);
        booking.setEquipment(equipment);
        booking.setStatus("PENDING");

        Booking saved = bookingRepository.save(booking);
        return ResponseEntity.ok("✅ Booking created for " + equipment.getTitle());
    }


    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {
        return ResponseEntity.ok(bookingRepository.findAll());
    }


    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam String status) {
        return bookingRepository.findById(id).map(booking -> {
            booking.setStatus(status);
            bookingRepository.save(booking);
            return ResponseEntity.ok("✅ Booking status updated to: " + status);
        }).orElse(ResponseEntity.badRequest().body("❌ Booking not found!"));
    }
}
