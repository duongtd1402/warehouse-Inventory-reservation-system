package com.example.warehouse.inventory.infrastructure.repository;

import com.example.warehouse.inventory.domain.model.Inventory;
import com.example.warehouse.inventory.domain.repository.InventoryRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class InventoryRepositoryAdapter implements InventoryRepositoryPort {

    private final JpaInventoryRepository jpaInventoryRepository;

    public InventoryRepositoryAdapter(JpaInventoryRepository jpaInventoryRepository) {
        this.jpaInventoryRepository = jpaInventoryRepository;
    }

    @Override
    public Optional<Inventory> findBySku(String sku) {
        return jpaInventoryRepository.findById(sku)
                .map(entity -> new Inventory(
                        entity.getSku(),
                        entity.getTotalStock(),
                        entity.getAvailableStock(),
                        entity.getReservedStock(),
                        entity.getVersion()
                ));
    }

    @Override
    public void save(Inventory inventory) {
        InventoryEntity entity = new InventoryEntity(
                inventory.getSku(),
                inventory.getTotalStock(),
                inventory.getAvailableStock(),
                inventory.getReservedStock(),
                inventory.getVersion()
        );
        jpaInventoryRepository.save(entity);
    }

    @Override
    public boolean tryReserveAtomic(String sku, int quantity) {
        int rowsUpdated = jpaInventoryRepository.reserveStockAtomic(sku, quantity);
        return rowsUpdated > 0;
    }
}
