package com.inventory.management.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 200)
    private String name;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "unit_cost", precision = 8)
    private Double unitCost = 0.00;

    @Enumerated(EnumType.STRING)
    @Column(name = "reorder_frequency", length = 20)
    private ReorderFrequency reorderFrequency = ReorderFrequency.Monthly;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum ReorderFrequency {
        Weekly,
        Monthly,
        Quarterly,
        OneTime
    }

    public Product() {}

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public Category getCategory() {
        return category;
    }
    public void setCategory(Category category) {
        this.category = category;
    }

    public Supplier getSupplier() {
        return supplier;
    }
    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public Double getUnitCost() {
        return unitCost;
    }
    public void setUnitCost(Double unitCost) {
        this.unitCost = unitCost;
    }

    public ReorderFrequency getReorderFrequency() {
        return reorderFrequency;
    }
    public void setReorderFrequency(ReorderFrequency reorderFrequency) {
        this.reorderFrequency = reorderFrequency;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
