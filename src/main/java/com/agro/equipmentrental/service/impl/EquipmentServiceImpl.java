package com.agro.equipmentrental.service.impl;

import com.agro.equipmentrental.entity.Equipment;
import com.agro.equipmentrental.entity.User;
import com.agro.equipmentrental.repository.EquipmentRepository;
import com.agro.equipmentrental.repository.UserRepository;
import com.agro.equipmentrental.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
public class EquipmentServiceImpl implements EquipmentService {

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public Equipment addEquipment(Long ownerId, Equipment equipment) {
        Optional<User> owner = userRepository.findById(ownerId);
        if (owner.isPresent()) {
            equipment.setOwner(owner.get());
            return equipmentRepository.save(equipment);
        }
        throw new RuntimeException("Owner not found");
    }

    @Override
    public List<Equipment> getAllEquipment() {
        return equipmentRepository.findAll();
    }

    @Override
    public List<Equipment> getAvailableEquipment() {
        return equipmentRepository.findByAvailableTrue();
    }

    @Override
    public Optional<Equipment> getEquipmentById(Long id) {
        return equipmentRepository.findById(id);
    }

    @Override
    public Equipment updateAvailability(Long id, boolean available) {
        Equipment eq = equipmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));
        eq.setAvailable(available);
        return equipmentRepository.save(eq);
    }
}
