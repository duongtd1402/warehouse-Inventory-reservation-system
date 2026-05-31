package com.example.warehouse.inventory.domain.model;

import java.time.LocalDateTime;

public class Product {
    private String sku;
    private String name;
    private String description;
    private LocalDateTime createdAt;

    public Product() {}

    public Product(String sku, String name, String description, LocalDateTime createdAt) {
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
