package com.example.warehouse.inventory.application.dto;

public class InventoryItemRequest {
    private String sku;
    private int quantity;

    public InventoryItemRequest() {}

    public InventoryItemRequest(String sku, int quantity) {
        this.sku = sku;
        this.quantity = quantity;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
