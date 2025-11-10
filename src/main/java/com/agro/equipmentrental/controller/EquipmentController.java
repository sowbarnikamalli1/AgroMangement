package com.agro.equipmentrental.controller;

import com.agro.equipmentrental.entity.Equipment;
import com.agro.equipmentrental.entity.User;
import com.agro.equipmentrental.repository.EquipmentRepository;
import com.agro.equipmentrental.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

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

    // ✅ Get all available equipment (for farmers)
    @GetMapping
    public ResponseEntity<List<Equipment>> getAllEquipments() {
        return ResponseEntity.ok(equipmentRepository.findByAvailableTrue());
    }

    // ✅ Get equipment by owner (for owner dashboard)
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<?> getOwnerEquipments(@PathVariable Long ownerId) {
        Optional<User> owner = userRepository.findById(ownerId);
        if (owner.isEmpty()) {
            return ResponseEntity.badRequest().body("❌ Owner not found!");
        }
        List<Equipment> equipments = equipmentRepository.findByOwner(owner.get());
        return ResponseEntity.ok(equipments);
    }

    // ✅ Add new equipment (owner adding)
    @PostMapping("/add/{ownerId}")
    public ResponseEntity<?> addEquipment(@PathVariable Long ownerId, @RequestBody Equipment equipment) {
        Optional<User> ownerOpt = userRepository.findById(ownerId);
        if (ownerOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("❌ Owner not found!");
        }

        User owner = ownerOpt.get();
        equipment.setOwner(owner);
        equipment.setAvailable(true);
        Equipment saved = equipmentRepository.save(equipment);

        return ResponseEntity.ok(saved); // ✅ Return saved equipment object (JSON)
    }

    // ✅ Update availability status
    @PutMapping("/{id}/status")
    public ResponseEntity<String> updateAvailability(@PathVariable Long id, @RequestParam boolean available) {
        Optional<Equipment> equipmentOpt = equipmentRepository.findById(id);
        if (equipmentOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("❌ Equipment not found!");
        }

        Equipment eq = equipmentOpt.get();
        eq.setAvailable(available);
        equipmentRepository.save(eq);
        return ResponseEntity.ok("✅ Equipment status updated!");
    }

    // ✅ Delete equipment
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEquipment(@PathVariable Long id) {
        Optional<Equipment> equipmentOpt = equipmentRepository.findById(id);
        if (equipmentOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("❌ Equipment not found!");
        }

        equipmentRepository.delete(equipmentOpt.get());
        return ResponseEntity.ok("✅ Equipment deleted successfully!");
    }
}
