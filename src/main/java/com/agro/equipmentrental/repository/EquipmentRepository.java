package com.agro.equipmentrental.repository;

import com.agro.equipmentrental.entity.Equipment;
import com.agro.equipmentrental.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    // ✅ Fetch all available equipment for farmers to browse
    List<Equipment> findByAvailableTrue();

    // ✅ Fetch all equipment belonging to a specific owner
    List<Equipment> findByOwner(User owner);
}
