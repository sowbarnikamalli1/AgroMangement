package com.agro.equipmentrental.controller;

import com.agro.equipmentrental.entity.Booking;
import com.agro.equipmentrental.entity.Payment;
import com.agro.equipmentrental.repository.BookingRepository;
import com.agro.equipmentrental.repository.PaymentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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

    // ✅ Make payment for a booking
    @PostMapping("/make/{bookingId}")
    public ResponseEntity<?> makePayment(@PathVariable Long bookingId, @RequestBody Payment paymentRequest) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
        if (bookingOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("❌ Booking not found!");
        }

        Booking booking = bookingOpt.get();

        // 🧩 Link both sides of relationship properly
        Payment payment = new Payment();
        payment.setAmount(paymentRequest.getAmount());
        payment.setPaymentMethod(paymentRequest.getPaymentMethod());
        payment.setStatus("SUCCESS");
        payment.setPaymentDate(LocalDateTime.now());
        payment.setBooking(booking);

        booking.setPayment(payment); // Very important!

        booking.setStatus("PAID");
        bookingRepository.save(booking); // Will also cascade to payment due to @OneToOne mapping

        return ResponseEntity.ok(paymentRepository.save(payment));
    }

    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        return ResponseEntity.ok(paymentRepository.findAll());
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<?> getPaymentByBooking(@PathVariable Long bookingId) {
        List<Payment> payments = paymentRepository.findByBooking_Id(bookingId);
        if (payments.isEmpty()) {
            return ResponseEntity.ok("No payment found for this booking.");
        }
        return ResponseEntity.ok(payments);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePayment(@PathVariable Long id) {
        return paymentRepository.findById(id).map(payment -> {
            paymentRepository.delete(payment);
            return ResponseEntity.ok("✅ Payment deleted successfully!");
        }).orElse(ResponseEntity.badRequest().body("❌ Payment not found!"));
    }
}
