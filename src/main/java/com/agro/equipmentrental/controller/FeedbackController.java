package com.agro.equipmentrental.controller;

import com.agro.equipmentrental.entity.Booking;
import com.agro.equipmentrental.entity.Equipment;
import com.agro.equipmentrental.entity.Feedback;
import com.agro.equipmentrental.repository.BookingRepository;
import com.agro.equipmentrental.repository.EquipmentRepository;
import com.agro.equipmentrental.repository.FeedbackRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedbacks")
@CrossOrigin(origins = "*")
public class FeedbackController {

    private final FeedbackRepository feedbackRepository;
    private final BookingRepository bookingRepository;
    private final EquipmentRepository equipmentRepository;

    public FeedbackController(FeedbackRepository feedbackRepository,
                              BookingRepository bookingRepository,
                              EquipmentRepository equipmentRepository) {
        this.feedbackRepository = feedbackRepository;
        this.bookingRepository = bookingRepository;
        this.equipmentRepository = equipmentRepository;
    }

    // ✅ Add Feedback (Farmer after booking)
    @PostMapping("/add/{bookingId}/{equipmentId}")
    public ResponseEntity<?> addFeedback(@PathVariable Long bookingId,
                                         @PathVariable Long equipmentId,
                                         @RequestBody Feedback feedback) {
        Booking booking = bookingRepository.findById(bookingId).orElse(null);
        Equipment equipment = equipmentRepository.findById(equipmentId).orElse(null);

        if (booking == null || equipment == null) {
            return ResponseEntity.badRequest().body(" Booking or Equipment not found!");
        }

        feedback.setBooking(booking);
        feedback.setEquipment(equipment);

        Feedback savedFeedback = feedbackRepository.save(feedback);
        return ResponseEntity.ok(savedFeedback);
    }

    // ✅ Get all feedbacks
    @GetMapping
    public ResponseEntity<List<Feedback>> getAllFeedbacks() {
        return ResponseEntity.ok(feedbackRepository.findAll());
    }

    // ✅ Get feedback by equipment (for owners)
    @GetMapping("/equipment/{equipmentId}")
    public ResponseEntity<List<Feedback>> getFeedbackByEquipment(@PathVariable Long equipmentId) {
        return ResponseEntity.ok(feedbackRepository.findByEquipmentId(equipmentId));
    }

    // ✅ Delete feedback (admin or owner)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFeedback(@PathVariable Long id) {
        if (!feedbackRepository.existsById(id)) {
            return ResponseEntity.badRequest().body(" Feedback not found!");
        }
        feedbackRepository.deleteById(id);
        return ResponseEntity.ok(" Feedback deleted successfully!");
    }
}
