package com.example.warehouse.inventory.domain.repository;

import com.example.warehouse.inventory.domain.model.Inventory;
import java.util.Optional;

public interface InventoryRepositoryPort {
    Optional<Inventory> findBySku(String sku);
    void save(Inventory inventory);
    boolean tryReserveAtomic(String sku, int quantity);
}
