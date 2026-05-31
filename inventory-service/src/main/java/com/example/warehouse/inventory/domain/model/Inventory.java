package com.example.warehouse.inventory.domain.model;

import com.example.warehouse.inventory.application.exception.InsufficientStockException;

public class Inventory {
    private String sku;
    private int totalStock;
    private int availableStock;
    private int reservedStock;
    private long version;

    public Inventory() {}

    public Inventory(String sku, int totalStock, int availableStock, int reservedStock, long version) {
        this.sku = sku;
        this.totalStock = totalStock;
        this.availableStock = availableStock;
        this.reservedStock = reservedStock;
        this.version = version;
    }

    public void reserve(int quantity) {
        if (availableStock < quantity) {
            throw new InsufficientStockException("Insufficient stock for SKU: " + sku + 
                ". Available: " + availableStock + ", Requested: " + quantity);
        }
        this.availableStock -= quantity;
        this.reservedStock += quantity;
    }

    public void confirm(int quantity) {
        if (this.reservedStock < quantity) {
            throw new IllegalArgumentException("Cannot confirm quantity larger than reserved stock for SKU: " + sku);
        }
        this.totalStock -= quantity;
        this.reservedStock -= quantity;
    }

    public void cancel(int quantity) {
        if (this.reservedStock < quantity) {
            throw new IllegalArgumentException("Cannot cancel quantity larger than reserved stock for SKU: " + sku);
        }
        this.availableStock += quantity;
        this.reservedStock -= quantity;
    }

    // Getters and Setters
    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public int getTotalStock() {
        return totalStock;
    }

    public void setTotalStock(int totalStock) {
        this.totalStock = totalStock;
    }

    public int getAvailableStock() {
        return availableStock;
    }

    public void setAvailableStock(int availableStock) {
        this.availableStock = availableStock;
    }

    public int getReservedStock() {
        return reservedStock;
    }

    public void setReservedStock(int reservedStock) {
        this.reservedStock = reservedStock;
    }

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }
}
