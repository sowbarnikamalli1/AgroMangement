package com.agro.equipmentrental.service;

import com.agro.equipmentrental.entity.Booking;
import java.util.List;
import java.util.Optional;


public interface BookingService {
    Booking createBooking(Long farmerId, Long equipmentId, Booking booking);
    List<Booking> getAllBookings();
    Optional<Booking> getBookingById(Long id);
    Booking updateBookingStatus(Long id, String status);
}
