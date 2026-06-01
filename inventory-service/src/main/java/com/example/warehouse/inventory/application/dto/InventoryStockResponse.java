package com.example.warehouse.inventory.application.dto;

public record InventoryStockResponse(
    String sku,
    int totalStock,
    int availableStock,
    int reservedStock
) {}
