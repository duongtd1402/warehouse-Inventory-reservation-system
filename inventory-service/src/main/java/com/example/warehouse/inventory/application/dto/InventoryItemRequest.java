package com.example.warehouse.inventory.application.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record InventoryItemRequest(
    @NotBlank(message = "SKU cannot be blank")
    String sku,

    @Min(value = 1, message = "Quantity must be at least 1")
    int quantity
) {}
