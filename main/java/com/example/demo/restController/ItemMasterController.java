package com.example.demo.restController;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.ItemMaster;
import com.example.demo.repository.ItemMasterRepository;

@CrossOrigin(origins = "*") 
@RestController
public class ItemMasterController {

    private final ItemMasterRepository repo;

    public ItemMasterController(ItemMasterRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/getItemList")
    public List<ItemMaster> getAll() {
        return repo.findAll();
    }

    
    @PostMapping("/api/item-master")
    public ResponseEntity<?> create(@RequestBody ItemMaster payload) {
        if (payload == null || payload.getItemName() == null || payload.getItemName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("itemName is required");
        }

        // Optional: prevent duplicates
        if (repo.existsByItemName(payload.getItemName().trim())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Item with same name already exists");
        }

        ItemMaster item = new ItemMaster();
        item.setItemName(payload.getItemName().trim());
        item.setCreatedAt(LocalDateTime.now());

        ItemMaster saved = repo.save(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }


    

}
