package com.agro.equipmentrental.controller;

import com.agro.equipmentrental.entity.Booking;
import com.agro.equipmentrental.entity.Payment;
import com.agro.equipmentrental.repository.BookingRepository;
import com.agro.equipmentrental.repository.PaymentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;


@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    public PaymentController(PaymentRepository paymentRepository, BookingRepository bookingRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
    }


    @PostMapping("/make/{bookingId}")
    public ResponseEntity<?> makePayment(@PathVariable Long bookingId, @RequestBody Payment payment) {
        Booking booking = bookingRepository.findById(bookingId).orElse(null);
        if (booking == null) {
            return ResponseEntity.badRequest().body("❌ Booking not found!");
        }

        payment.setBooking(booking);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setStatus("SUCCESS");

        paymentRepository.save(payment);
        return ResponseEntity.ok("✅ Payment recorded for booking ID: " + bookingId);
    }


    @GetMapping
    public ResponseEntity<?> getAllPayments() {
        return ResponseEntity.ok(paymentRepository.findAll());
    }
}
