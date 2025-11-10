package com.agro.equipmentrental.controller;

import com.agro.equipmentrental.entity.Booking;
import com.agro.equipmentrental.entity.Equipment;
import com.agro.equipmentrental.entity.User;
import com.agro.equipmentrental.repository.BookingRepository;
import com.agro.equipmentrental.repository.EquipmentRepository;
import com.agro.equipmentrental.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    private final BookingRepository bookingRepository;
    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;

    public BookingController(BookingRepository bookingRepository,
                             EquipmentRepository equipmentRepository,
                             UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
    }

    // ✅ Create a Booking
    @PostMapping("/create/{farmerId}/{equipmentId}")
    public ResponseEntity<?> createBooking(@PathVariable Long farmerId,
                                           @PathVariable Long equipmentId,
                                           @RequestBody Booking bookingRequest) {

        Map<String, Object> response = new HashMap<>();

        // --- Validation ---
        Optional<User> farmerOpt = userRepository.findById(farmerId);
        Optional<Equipment> equipmentOpt = equipmentRepository.findById(equipmentId);

        if (farmerOpt.isEmpty() || equipmentOpt.isEmpty()) {
            response.put("status", "error");
            response.put("message", "❌ Farmer or Equipment not found!");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // --- Create Booking ---
        User farmer = farmerOpt.get();
        Equipment equipment = equipmentOpt.get();

        Booking booking = new Booking();
        booking.setFarmer(farmer);
        booking.setEquipment(equipment);
        booking.setStartDate(bookingRequest.getStartDate() != null ? bookingRequest.getStartDate() : LocalDate.now());
        booking.setEndDate(bookingRequest.getEndDate());
        booking.setStatus("PENDING");

        Booking saved = bookingRepository.save(booking);

        response.put("status", "success");
        response.put("message", "✅ Booking created successfully for equipment: " + equipment.getTitle());
        response.put("booking", saved);

        return ResponseEntity.ok(response);
    }

    // ✅ Get All Bookings (Admin)
    @GetMapping
    public ResponseEntity<?> getAllBookings() {
        List<Booking> bookings = bookingRepository.findAll();
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("total", bookings.size());
        response.put("bookings", bookings);
        return ResponseEntity.ok(response);
    }

    // ✅ Get Bookings by Farmer
    @GetMapping("/farmer/{farmerId}")
    public ResponseEntity<?> getBookingsByFarmer(@PathVariable Long farmerId) {
        Optional<User> farmerOpt = userRepository.findById(farmerId);
        if (farmerOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", "error", "message", " Farmer not found!"));
        }
        List<Booking> bookings = bookingRepository.findByFarmer(farmerOpt.get());
        return ResponseEntity.ok(Map.of("status", "success", "bookings", bookings));
    }

    // ✅ Get Bookings by Equipment Owner
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<?> getBookingsByOwner(@PathVariable Long ownerId) {
        Optional<User> ownerOpt = userRepository.findById(ownerId);
        if (ownerOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", "error", "message", " Owner not found!"));
        }

        List<Booking> bookings = bookingRepository.findByEquipmentOwner(ownerOpt.get());
        return ResponseEntity.ok(Map.of("status", "success", "bookings", bookings));
    }

    // ✅ Update Booking Status
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Map<String, Object> response = new HashMap<>();

        Optional<Booking> bookingOpt = bookingRepository.findById(id);
        if (bookingOpt.isEmpty()) {
            response.put("status", "error");
            response.put("message", " Booking not found!");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        Booking booking = bookingOpt.get();
        booking.setStatus(status.toUpperCase());
        bookingRepository.save(booking);

        response.put("status", "success");
        response.put("message", " Booking status updated to: " + status);
        response.put("booking", booking);

        return ResponseEntity.ok(response);
    }

    // ✅ Delete Booking (optional)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBooking(@PathVariable Long id) {
        if (!bookingRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", "error", "message", " Booking not found!"));
        }
        bookingRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("status", "success", "message", "✅ Booking deleted successfully."));
    }
}
