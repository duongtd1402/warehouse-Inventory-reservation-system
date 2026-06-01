package com.example.warehouse.inventory.presentation.controller;

import com.example.warehouse.inventory.application.dto.InventoryItemRequest;
import com.example.warehouse.inventory.application.dto.InventoryReserveRequest;
import com.example.warehouse.inventory.application.service.InventoryApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/internal/inventory")
@Validated
public class InternalInventoryController {

    private final InventoryApplicationService inventoryApplicationService;

    public InternalInventoryController(InventoryApplicationService inventoryApplicationService) {
        this.inventoryApplicationService = inventoryApplicationService;
    }

    @PostMapping("/reserve")
    public ResponseEntity<Void> reserve(@Valid @RequestBody InventoryReserveRequest request) {
        inventoryApplicationService.reserve(request.reservationId(), request.items());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/confirm")
    public ResponseEntity<Void> confirm(@RequestBody List<@Valid InventoryItemRequest> items) {
        inventoryApplicationService.confirm(items);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/cancel")
    public ResponseEntity<Void> cancel(@RequestBody List<@Valid InventoryItemRequest> items) {
        inventoryApplicationService.cancel(items);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{sku}")
    public ResponseEntity<com.example.warehouse.inventory.application.dto.InventoryStockResponse> getStock(@PathVariable("sku") String sku) {
        com.example.warehouse.inventory.application.dto.InventoryStockResponse stock = inventoryApplicationService.getStock(sku);
        return ResponseEntity.ok(stock);
    }
}
