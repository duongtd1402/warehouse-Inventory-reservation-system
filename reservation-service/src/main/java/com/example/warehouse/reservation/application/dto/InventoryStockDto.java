package com.example.warehouse.reservation.application.dto;

public record InventoryStockDto(
    String sku,
    int totalStock,
    int availableStock,
    int reservedStock
) {}
