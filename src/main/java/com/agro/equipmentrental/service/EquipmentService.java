package com.agro.equipmentrental.service;

import com.agro.equipmentrental.entity.Equipment;
import java.util.List;
import java.util.Optional;


public interface EquipmentService {
    Equipment addEquipment(Long ownerId, Equipment equipment);
    List<Equipment> getAllEquipment();
    List<Equipment> getAvailableEquipment();
    Optional<Equipment> getEquipmentById(Long id);
    Equipment updateAvailability(Long id, boolean available);
}
