package com.agro.equipmentrental.service.impl;

import com.agro.equipmentrental.entity.Booking;
import com.agro.equipmentrental.entity.Equipment;
import com.agro.equipmentrental.entity.Feedback;
import com.agro.equipmentrental.repository.BookingRepository;
import com.agro.equipmentrental.repository.EquipmentRepository;
import com.agro.equipmentrental.repository.FeedbackRepository;
import com.agro.equipmentrental.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class FeedbackServiceImpl implements FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Override
    public Feedback addFeedback(Long bookingId, Long equipmentId, Feedback feedback) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        Equipment eq = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));

        feedback.setBooking(booking);
        feedback.setEquipment(eq);
        return feedbackRepository.save(feedback);
    }

    @Override
    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }
}
