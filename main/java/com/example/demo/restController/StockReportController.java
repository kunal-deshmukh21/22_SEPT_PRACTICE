package com.example.demo.restController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.InventoryMain;
import com.example.demo.model.ItemMaster;
import com.example.demo.model.StockLedger;
import com.example.demo.repository.InventoryRepository;
import com.example.demo.repository.ItemMasterRepository;
import com.example.demo.repository.StockLedgerRepository;

@RestController
public class StockReportController {

    private final StockLedgerRepository stockLedgerRepository;

    @Autowired
    InventoryRepository inventoryRepository;

    @Autowired
    ItemMasterRepository itemMasterRepository;

    public StockReportController(StockLedgerRepository stockLedgerRepository) {
        this.stockLedgerRepository = stockLedgerRepository;
    }

    @GetMapping("/api/items")
    public List<Map<String, Object>> getItemsReport() {
        return stockLedgerRepository.getPendingItemReport();
    }

    // @PostMapping("/api/saveDS")
    // public ResponseEntity<String> saveData(@RequestParam("items[]") List<String> items) {
    //     try {
    //         for (String itemJson : items) {
    //             ObjectMapper objectMapper = new ObjectMapper();
    //             ItemData itemData = objectMapper.readValue(itemJson, ItemData.class);
    //             ItemMaster itemMaster = itemMasterRepository.findById(itemData.getItemId())
    //                     .orElseThrow(() -> new RuntimeException("Item not found with ID: " + itemData.getItemId()));
    //             InventoryMain inv = inventoryRepository.findByItem(itemMaster).orElse(new InventoryMain());
    //             inv.setItem(itemMaster);
    //             if (inv.getRequestId() != null) {
    //                 inv.setQuantity(itemData.getGrandTotal());
    //             } else {
    //                 inv.setQuantity(itemData.getGrandTotal());
    //             }
    //             inv.setModifiedDt(LocalDateTime.now());
    //             inventoryRepository.save(inv);
    //             String[] stocks = itemData.getStockId().split(",");
    //             for (String stockIdStr : stocks) {
    //                 Integer stockId = Integer.valueOf(stockIdStr.trim());
    //                 StockLedger stock = stockLedgerRepository.findById(stockId).orElseThrow(() -> new RuntimeException("Stock not found with id " + stockId));
    //                 stock.setStatus(1);
    //                 stock.setBatchNo(itemData.getBatchNo()); 
    //                 stock.setEsl(itemData.getEsl());
    //                 stock.setModifiedDt(LocalDateTime.now());
    //                 stockLedgerRepository.save(stock);
    //             }
    //         }
    //         return ResponseEntity.ok("Data saved successfully");
    //     } catch (JsonProcessingException e) {
    //         return ResponseEntity.status(500).body("Error saving data: " + e.getMessage());
    //     }
    // }
    @PostMapping("/api/saveDS")
    public ResponseEntity<String> saveData() {
        try {
            // Fetch data directly from the repository
            List<Map<String, Object>> itemReports = stockLedgerRepository.getPendingItemReportBatchAndEslWise();

            for (Map<String, Object> report : itemReports) {
                // Extract data from the report map
                String esl = (String) report.get("esl");

                // Cast item_id to Long first and then convert to Integer
                int itemIdLong = (Integer) report.get("item_id");
                // Integer itemId = itemIdLong.intValue();  // Convert Long to Integer

                String stockIdsStr = (String) report.get("stock_ids");
                String batchNo = (String) report.get("batch_no");
                int totalReceived = ((Number) report.get("total_received")).intValue();
                int totalRequested = ((Number) report.get("total_requested")).intValue();
                int currentStock = ((Number) report.get("current_stock")).intValue();

                int qty = currentStock - totalRequested + totalReceived;

                // Find the ItemMaster based on the item_id
                ItemMaster itemMaster = itemMasterRepository.findById(itemIdLong)
                        .orElseThrow(() -> new RuntimeException("Item not found with ID: " + itemIdLong));

                // Find InventoryMain based on the combination of item_id, batch_no, and esl
                InventoryMain inv = inventoryRepository.findByItemAndBatchNoAndEsl(itemMaster, batchNo, esl)
                        .orElse(new InventoryMain()); // if not found, create a new one

                // Set values
                inv.setItem(itemMaster);
                inv.setQuantity(qty);  // Update the quantity
                inv.setBatchNo(batchNo);
                inv.setEsl(esl);
                inv.setModifiedDt(LocalDateTime.now());

                // Save (either update existing or insert new)
                inventoryRepository.save(inv);

                // Process the stock IDs and update StockLedger entries
                String[] stockIds = stockIdsStr.split(",");
                for (String stockIdStr : stockIds) {
                    Integer stockId = Integer.valueOf(stockIdStr.trim());
                    StockLedger stock = stockLedgerRepository.findById(stockId)
                            .orElseThrow(() -> new RuntimeException("Stock not found with id " + stockId));

                    stock.setStatus(1);  // Mark as processed (or any status you need)
                    stock.setModifiedDt(LocalDateTime.now());
                    stockLedgerRepository.save(stock);
                }
            }

            return ResponseEntity.ok("Data saved successfully");
        } catch (NumberFormatException e) {
            return ResponseEntity.status(500).body("Error saving data: " + e.getMessage());
        }
    }

    @GetMapping("/getInventory")
    public List<InventoryMain> getInventory() {
        return inventoryRepository.findAll();
    }

}
