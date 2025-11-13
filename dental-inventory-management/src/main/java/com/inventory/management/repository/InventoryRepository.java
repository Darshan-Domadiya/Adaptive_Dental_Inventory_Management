package com.inventory.management.repository;

import com.inventory.management.model.Inventory;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface InventoryRepository extends JpaRepository<Inventory, Integer> {

    @Query("SELECT i FROM Inventory i WHERE i.currentStock < i.minStock")
    List<Inventory> findLowStockItems();

    @Query("SELECT i FROM Inventory i JOIN i.product p WHERE LOWER(p.reorderFrequency) = LOWER(:freq)")
    List<Inventory> findByReorderFrequency(String freq);
}
