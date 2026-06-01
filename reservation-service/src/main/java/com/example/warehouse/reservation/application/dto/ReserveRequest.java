package com.example.warehouse.reservation.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record ReserveRequest(
    @NotBlank(message = "Order ID cannot be blank")
    String orderId,

    @NotEmpty(message = "Items list cannot be empty")
    @Valid
    List<ItemRequest> items
) {}
