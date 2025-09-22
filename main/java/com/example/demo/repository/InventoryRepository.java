package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.InventoryMain;
import com.example.demo.model.ItemMaster;

@Repository
public interface InventoryRepository extends JpaRepository<InventoryMain, Integer> {
    Optional<InventoryMain> findByItem(ItemMaster item);
    Optional<InventoryMain> findByItemAndBatchNoAndEsl(ItemMaster item, String batchNo, String esl);

}
