package com.example.warehouse.inventory.application.service;

import com.example.warehouse.inventory.application.dto.InventoryItemRequest;
import com.example.warehouse.inventory.application.exception.InsufficientStockException;
import com.example.warehouse.inventory.domain.model.Inventory;
import com.example.warehouse.inventory.domain.repository.InventoryRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryApplicationService {

    private final InventoryRepositoryPort inventoryRepository;
    private final DistributedLockService lockService;

    public InventoryApplicationService(InventoryRepositoryPort inventoryRepository, DistributedLockService lockService) {
        this.inventoryRepository = inventoryRepository;
        this.lockService = lockService;
    }

    @Transactional
    public void reserve(String reservationId, List<InventoryItemRequest> items) {
        // Sort SKUs alphabetically to prevent deadlocks when locking multiple items
        List<String> sortedSkus = items.stream()
                .map(InventoryItemRequest::getSku)
                .sorted()
                .toList();

        lockService.executeWithLock(sortedSkus, () -> {
            for (InventoryItemRequest item : items) {
                boolean success = inventoryRepository.tryReserveAtomic(item.getSku(), item.getQuantity());
                if (!success) {
                    throw new InsufficientStockException("Insufficient stock or product not found for SKU: " + item.getSku());
                }
            }
            return null;
        });
    }

    @Transactional
    public void confirm(List<InventoryItemRequest> items) {
        List<String> sortedSkus = items.stream()
                .map(InventoryItemRequest::getSku)
                .sorted()
                .toList();

        lockService.executeWithLock(sortedSkus, () -> {
            for (InventoryItemRequest item : items) {
                Inventory inventory = inventoryRepository.findBySku(item.getSku())
                        .orElseThrow(() -> new IllegalArgumentException("SKU not found: " + item.getSku()));
                inventory.confirm(item.getQuantity());
                inventoryRepository.save(inventory);
            }
            return null;
        });
    }

    @Transactional
    public void cancel(List<InventoryItemRequest> items) {
        List<String> sortedSkus = items.stream()
                .map(InventoryItemRequest::getSku)
                .sorted()
                .toList();

        lockService.executeWithLock(sortedSkus, () -> {
            for (InventoryItemRequest item : items) {
                Inventory inventory = inventoryRepository.findBySku(item.getSku())
                        .orElseThrow(() -> new IllegalArgumentException("SKU not found: " + item.getSku()));
                inventory.cancel(item.getQuantity());
                inventoryRepository.save(inventory);
            }
            return null;
        });
    }

    @Transactional(readOnly = true)
    public com.example.warehouse.inventory.application.dto.InventoryStockResponse getStock(String sku) {
        Inventory inventory = inventoryRepository.findBySku(sku)
                .orElseThrow(() -> new IllegalArgumentException("SKU not found: " + sku));
        return new com.example.warehouse.inventory.application.dto.InventoryStockResponse(
                inventory.getSku(),
                inventory.getTotalStock(),
                inventory.getAvailableStock(),
                inventory.getReservedStock()
        );
    }
}
