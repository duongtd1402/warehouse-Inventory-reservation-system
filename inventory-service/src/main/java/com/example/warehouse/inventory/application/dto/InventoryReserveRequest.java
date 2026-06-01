package com.example.warehouse.inventory.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record InventoryReserveRequest(
    @NotBlank(message = "Reservation ID cannot be blank")
    String reservationId,

    @NotEmpty(message = "Items list cannot be empty")
    @Valid
    List<InventoryItemRequest> items
) {}
