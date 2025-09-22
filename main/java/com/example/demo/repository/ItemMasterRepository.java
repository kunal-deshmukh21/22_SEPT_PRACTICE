package com.example.demo.repository;

import com.example.demo.model.ItemMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemMasterRepository extends JpaRepository<ItemMaster, Integer> {
    // optional helper
    boolean existsByItemName(String itemName);
}
