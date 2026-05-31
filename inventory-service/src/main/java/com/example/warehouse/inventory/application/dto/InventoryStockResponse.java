package com.example.warehouse.inventory.application.dto;

public class InventoryStockResponse {
    private String sku;
    private int totalStock;
    private int availableStock;
    private int reservedStock;

    public InventoryStockResponse() {}

    public InventoryStockResponse(String sku, int totalStock, int availableStock, int reservedStock) {
        this.sku = sku;
        this.totalStock = totalStock;
        this.availableStock = availableStock;
        this.reservedStock = reservedStock;
    }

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
}
