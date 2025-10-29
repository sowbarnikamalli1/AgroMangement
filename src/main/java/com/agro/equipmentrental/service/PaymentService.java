package com.agro.equipmentrental.service;

import com.agro.equipmentrental.entity.Payment;
import java.util.List;


public interface PaymentService {
    Payment makePayment(Long bookingId, Payment payment);
    List<Payment> getAllPayments();
}
