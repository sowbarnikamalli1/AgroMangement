package com.agro.equipmentrental.controller;

import com.agro.equipmentrental.entity.Equipment;
import com.agro.equipmentrental.repository.EquipmentRepository;
import com.agro.equipmentrental.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/equipments")
@CrossOrigin(origins = "*")
public class EquipmentController {

    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;

    public EquipmentController(EquipmentRepository equipmentRepository, UserRepository userRepository) {
        this.equipmentRepository = equipmentRepository;
        this.userRepository = userRepository;
    }


    @GetMapping
    public ResponseEntity<List<Equipment>> getAllEquipments() {
        return ResponseEntity.ok(equipmentRepository.findByAvailableTrue());
    }


    @PostMapping("/add/{ownerId}")
    public ResponseEntity<?> addEquipment(@PathVariable Long ownerId, @RequestBody Equipment equipment) {
        return userRepository.findById(ownerId).map(owner -> {
            equipment.setOwner(owner);
            Equipment saved = equipmentRepository.save(equipment);
            return ResponseEntity.ok("✅ Equipment added: " + saved.getTitle());
        }).orElse(ResponseEntity.badRequest().body("❌ Owner not found!"));
    }


    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateAvailability(@PathVariable Long id, @RequestParam boolean available) {
        return equipmentRepository.findById(id).map(eq -> {
            eq.setAvailable(available);
            equipmentRepository.save(eq);
            return ResponseEntity.ok("✅ Equipment status updated!");
        }).orElse(ResponseEntity.badRequest().body("❌ Equipment not found!"));
    }
}
