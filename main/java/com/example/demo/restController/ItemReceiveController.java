package com.example.demo.restController;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.ItemMaster;
import com.example.demo.model.ItemReceive;
import com.example.demo.model.StockLedger;
import com.example.demo.repository.ItemMasterRepository;
import com.example.demo.repository.ItemReceiveRepository;
import com.example.demo.repository.StockLedgerRepository;

@RestController
@CrossOrigin(origins = "*")
public class ItemReceiveController {

    private final ItemMasterRepository itemRepo;
    private final ItemReceiveRepository receiveRepo;

    @Autowired
    StockLedgerRepository stockLedgerRepository;

    public ItemReceiveController(ItemMasterRepository itemRepo, ItemReceiveRepository receiveRepo) {
        this.itemRepo = itemRepo;
        this.receiveRepo = receiveRepo;
    }

    @PostMapping("/saveItemReceive")
    public ResponseEntity<?> saveItemReceive(@RequestBody ItemReceive payload) {
        if (payload.getItem() == null || payload.getItem().getItemId() == null) {
            return ResponseEntity.badRequest().body("Item ID is required");
        }
        if (payload.getQuantity() == null || payload.getQuantity() <= 0) {
            return ResponseEntity.badRequest().body("Quantity must be greater than 0");
        }
        if (payload.getBatchNo() == null) {
            return ResponseEntity.badRequest().body("Batch Number Must be Enter");
        }
        if (payload.getEsl() == null) {
            return ResponseEntity.badRequest().body("ESL Date Must be Enter");
        }

        // Check if item exists
        ItemMaster item = itemRepo.findById(payload.getItem().getItemId()).orElse(null);
        if (item == null) {
            return ResponseEntity.badRequest().body("Item not found");
        }

        // Save into item_receive table
        ItemReceive receive = new ItemReceive();
        receive.setItem(item);
        receive.setBatchNo(payload.getBatchNo());
        receive.setEsl(payload.getEsl());
        receive.setQuantity(payload.getQuantity());
        receive.setReceivedAt(LocalDateTime.now());

        ItemReceive saved = receiveRepo.save(receive);

        // Save into stock_ledger (transaction record)
        StockLedger ledger = new StockLedger();
        ledger.setItem(item);
        ledger.setQuantity(payload.getQuantity());
        ledger.setBatchNo(payload.getBatchNo());
        ledger.setEsl(payload.getEsl());
        ledger.setModifiedDt(LocalDateTime.now());
        ledger.setStatus(0);
        ledger.setType("RECEIVE");
        stockLedgerRepository.save(ledger);

        return ResponseEntity.ok(saved);
    }

    @GetMapping("/getReceivedItems")
    public List<ItemReceive> getReceivedItems() {
        return receiveRepo.findAll();
    }
}
