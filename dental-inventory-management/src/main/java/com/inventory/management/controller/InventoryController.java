package com.inventory.management.controller;

import com.inventory.management.model.Inventory;
import com.inventory.management.service.InventoryService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public ResponseEntity<?> getAllInventory() {
        try {
            List<Inventory> inventories = inventoryService.getAllInventories();

            if (inventories.isEmpty()) {
                return ResponseEntity.noContent().build(); // HTTP 204
            }

            return ResponseEntity.ok(inventories); // HTTP 200 with data
        } catch (Exception e) {
            return ResponseEntity
                    .status(500)
                    .body("Failed to fetch inventory: " + e.getMessage()); // HTTP 500
        }
    }

    // GET /api/inventory/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getInventoryById(@PathVariable Integer id) {
        try {
            Inventory inventory = inventoryService.getInventoryById(id);

            if (inventory == null) {
                return ResponseEntity.status(404).body("Inventory not found for id: " + id);
            }

            return ResponseEntity.ok(inventory); // 200 OK
        } catch (Exception e) {
            return ResponseEntity
                    .status(500)
                    .body("Failed to fetch inventory: " + e.getMessage()); // 500 Internal Server Error
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateInventoryStock(
            @PathVariable Integer id,
            @RequestBody Inventory inventoryRequest) {
        try {
            if (inventoryRequest.getCurrentStock() == null) {
                return ResponseEntity.badRequest().body("Stock field is required");
            }

            Inventory existingInventory = inventoryService.getInventoryById(id);

            if (existingInventory == null) {
                return ResponseEntity.status(404).body("Inventory not found for id: " + id);
            }

            Integer stock = inventoryRequest.getCurrentStock();

            // Validation checks
            if (stock < 0) {
                return ResponseEntity.badRequest().body("Stock cannot be negative");
            }
            if (stock < existingInventory.getMinStock()) {
                return ResponseEntity.badRequest().body(
                        "Stock should not be less than minimum stock (" +
                                existingInventory.getMinStock() + ")");
            }
            if (stock > existingInventory.getMaxStock()) {
                return ResponseEntity.badRequest().body(
                        "Stock should not exceed maximum stock (" +
                                existingInventory.getMaxStock() + ")");
            }

            Inventory updatedInventory = inventoryService.updateStock(id, stock);

            return ResponseEntity.ok(updatedInventory); // 200 Success

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error updating stock: " + e.getMessage());
        }
    }

    @GetMapping("/low-stock")
    public ResponseEntity<Object> getLowStockItems() {
        try {
            List<Inventory> lowStockItems = inventoryService.getLowStockItems();

            if (lowStockItems.isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK)
                        .body(" All inventory is in stock. No low stock items!");
            }

            return ResponseEntity.ok(lowStockItems);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching low stock items: " + e.getMessage());
        }
    }

    // GET /api/inventory/by-frequency/{freq}
    @GetMapping("/by-frequency/{freq}")
    public ResponseEntity<Object> getItemsByFrequency(@PathVariable String freq) {
        try {
            List<Inventory> items = inventoryService.getItemsByFrequency(freq);

            if (items.isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK)
                        .body("No items found for reorder frequency: " + freq);
            }

            return ResponseEntity.ok(items);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error fetching inventory: " + e.getMessage());
        }
    }

}
