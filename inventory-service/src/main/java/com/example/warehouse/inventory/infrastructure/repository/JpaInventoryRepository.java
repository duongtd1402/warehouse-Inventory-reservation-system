package com.example.warehouse.inventory.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaInventoryRepository extends JpaRepository<InventoryEntity, String> {

    @Modifying
    @Query("UPDATE InventoryEntity i " +
           "SET i.availableStock = i.availableStock - :quantity, " +
           "    i.reservedStock = i.reservedStock + :quantity " +
           "WHERE i.sku = :sku AND i.availableStock >= :quantity")
    int reserveStockAtomic(@Param("sku") String sku, @Param("quantity") int quantity);
}
