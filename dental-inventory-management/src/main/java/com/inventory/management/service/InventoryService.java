package com.inventory.management.service;

import com.inventory.management.model.Inventory;
import com.inventory.management.repository.InventoryRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    // get all the inventory list.
    public List<Inventory> getAllInventories() {
        try {
            return inventoryRepository.findAll();
        } catch (Exception e) {
            throw new RuntimeException("Database error while fetching inventory", e);
        }
    }

    // get inventory by id.
    public Inventory getInventoryById(Integer id) {
        try {
            return inventoryRepository.findById(id).orElse(null);
        } catch (Exception e) {
            throw new RuntimeException("Database error while fetching inventory with ID: " + id, e);
        }
    }

    // update stock by id.
    public Inventory updateStock(Integer id, Integer stock) {
        Inventory inventory = inventoryRepository.findById(id).orElse(null);
        if (inventory != null) {
            inventory.setCurrentStock(stock);
            return inventoryRepository.save(inventory);
        }
        return null;
    }

    // low stock items.
    public List<Inventory> getLowStockItems() {
        return inventoryRepository.findLowStockItems();
    }

    public List<Inventory> getItemsByFrequency(String freq) {
        return inventoryRepository.findByReorderFrequency(freq);
    }

}
