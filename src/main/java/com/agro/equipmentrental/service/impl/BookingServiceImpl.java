package com.agro.equipmentrental.service.impl;

import com.agro.equipmentrental.entity.Booking;
import com.agro.equipmentrental.entity.Equipment;
import com.agro.equipmentrental.entity.User;
import com.agro.equipmentrental.repository.BookingRepository;
import com.agro.equipmentrental.repository.EquipmentRepository;
import com.agro.equipmentrental.repository.UserRepository;
import com.agro.equipmentrental.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
public class BookingServiceImpl implements BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public Booking createBooking(Long farmerId, Long equipmentId, Booking booking) {
        User farmer = userRepository.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));
        Equipment eq = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));

        if (!eq.isAvailable()) {
            throw new RuntimeException("Equipment is not available for booking");
        }

        eq.setAvailable(false); // mark as booked
        booking.setFarmer(farmer);
        booking.setEquipment(eq);
        booking.setStatus("CONFIRMED");

        equipmentRepository.save(eq);
        return bookingRepository.save(booking);
    }

    @Override
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Override
    public Optional<Booking> getBookingById(Long id) {
        return bookingRepository.findById(id);
    }

    @Override
    public Booking updateBookingStatus(Long id, String status) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        booking.setStatus(status);
        return bookingRepository.save(booking);
    }
}
