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
import com.example.demo.model.ItemRequest;
import com.example.demo.model.StockLedger;
import com.example.demo.repository.ItemMasterRepository;
import com.example.demo.repository.ItemRequestRepository;
import com.example.demo.repository.StockLedgerRepository;

@RestController
@CrossOrigin(origins = "*")
public class ItemRequestController {

    private final ItemMasterRepository itemRepo;
    private final ItemRequestRepository requestRepo;

    @Autowired
    StockLedgerRepository stockLedgerRepository;

    public ItemRequestController(ItemMasterRepository itemRepo, ItemRequestRepository requestRepo) {
        this.itemRepo = itemRepo;
        this.requestRepo = requestRepo;
    }

    // Save received item
    @PostMapping("/saveItemRequest")
    public ResponseEntity<?> saveItemRequest(@RequestBody ItemRequest payload) {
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

        ItemMaster item = itemRepo.findById(payload.getItem().getItemId()).orElse(null);
        if (item == null) {
            return ResponseEntity.badRequest().body("Item not found");
        }

        ItemRequest receive = new ItemRequest();
        receive.setItem(item);
        receive.setQuantity(payload.getQuantity());
        receive.setBatchNo(payload.getBatchNo());
        receive.setEsl(payload.getEsl());
        receive.setRequestedAt(LocalDateTime.now());

        ItemRequest saved = requestRepo.save(receive);
        StockLedger ledger = new StockLedger();
        ledger.setItem(item);
        ledger.setQuantity(payload.getQuantity());
        ledger.setBatchNo(payload.getBatchNo());
        ledger.setEsl(payload.getEsl());
        ledger.setModifiedDt(LocalDateTime.now());
        ledger.setStatus(0);
        ledger.setType("REQUEST");
        stockLedgerRepository.save(ledger);

        return ResponseEntity.ok(saved);
    }

    @GetMapping("/getRequestItems")
    public List<ItemRequest> getRequestItems() {
        return requestRepo.findAll();
    }

    @GetMapping("/getAllStockLedger")
    public ResponseEntity<List<StockLedger>> getAllStockLedger() {
        List<StockLedger> list = (List<StockLedger>) stockLedgerRepository.findAll();
        return ResponseEntity.ok(list);
    }
}
