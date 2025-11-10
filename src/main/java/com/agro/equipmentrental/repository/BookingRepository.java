package com.agro.equipmentrental.repository;

import com.agro.equipmentrental.entity.Booking;
import com.agro.equipmentrental.entity.Equipment;
import com.agro.equipmentrental.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // ✅ Find all bookings made by a specific farmer
    List<Booking> findByFarmer(User farmer);

    // ✅ Find all bookings for equipment owned by a specific owner
    List<Booking> findByEquipmentOwner(User owner);

    // (Optional) Find bookings by equipment
    List<Booking> findByEquipment(Equipment equipment);
}
