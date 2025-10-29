package com.agro.equipmentrental.service;

import com.agro.equipmentrental.entity.Feedback;
import java.util.List;


public interface FeedbackService {
    Feedback addFeedback(Long bookingId, Long equipmentId, Feedback feedback);
    List<Feedback> getAllFeedback();
}
