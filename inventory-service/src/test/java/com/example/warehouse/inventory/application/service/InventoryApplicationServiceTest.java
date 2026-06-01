package com.example.warehouse.inventory.application.service;

import com.example.warehouse.inventory.application.dto.InventoryItemRequest;
import com.example.warehouse.inventory.application.exception.InsufficientStockException;
import com.example.warehouse.inventory.domain.repository.InventoryRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryApplicationServiceTest {

    @Mock
    private InventoryRepositoryPort inventoryRepository;

    @Mock
    private DistributedLockService lockService;

    @InjectMocks
    private InventoryApplicationService inventoryApplicationService;

    @BeforeEach
    void setUp() {
        // Configure lockService to execute the supplier immediately in unit tests
        lenient().when(lockService.executeWithLock(any(), any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(1);
            return supplier.get();
        });
    }

    @Test
    void reserve_withSufficientStock_shouldSucceed() {
        when(inventoryRepository.tryReserveAtomic("A100", 5)).thenReturn(true);

        List<InventoryItemRequest> items = List.of(new InventoryItemRequest("A100", 5));
        inventoryApplicationService.reserve("RES-1", items);

        verify(inventoryRepository, times(1)).tryReserveAtomic("A100", 5);
    }

    @Test
    void reserve_withInsufficientStock_shouldThrowException() {
        when(inventoryRepository.tryReserveAtomic("A100", 5)).thenReturn(false);

        List<InventoryItemRequest> items = List.of(new InventoryItemRequest("A100", 5));
        assertThrows(InsufficientStockException.class, () -> 
            inventoryApplicationService.reserve("RES-1", items)
        );

        verify(inventoryRepository, times(1)).tryReserveAtomic("A100", 5);
    }

    @Test
    void confirm_withExistingSku_shouldDeductReservedStockAndTotalStock() {
        com.example.warehouse.inventory.domain.model.Inventory inventory = new com.example.warehouse.inventory.domain.model.Inventory("A100", 10, 5, 5, 0L);
        when(inventoryRepository.findBySku("A100")).thenReturn(java.util.Optional.of(inventory));

        List<InventoryItemRequest> items = List.of(new InventoryItemRequest("A100", 5));
        inventoryApplicationService.confirm(items);

        verify(inventoryRepository, times(1)).save(inventory);
        org.junit.jupiter.api.Assertions.assertEquals(5, inventory.getTotalStock());
        org.junit.jupiter.api.Assertions.assertEquals(0, inventory.getReservedStock());
    }

    @Test
    void confirm_withNonExistingSku_shouldThrowException() {
        when(inventoryRepository.findBySku("A100")).thenReturn(java.util.Optional.empty());

        List<InventoryItemRequest> items = List.of(new InventoryItemRequest("A100", 5));
        assertThrows(IllegalArgumentException.class, () -> 
            inventoryApplicationService.confirm(items)
        );
    }

    @Test
    void cancel_withExistingSku_shouldReleaseReservedStockBackToAvailable() {
        com.example.warehouse.inventory.domain.model.Inventory inventory = new com.example.warehouse.inventory.domain.model.Inventory("A100", 10, 5, 5, 0L);
        when(inventoryRepository.findBySku("A100")).thenReturn(java.util.Optional.of(inventory));

        List<InventoryItemRequest> items = List.of(new InventoryItemRequest("A100", 5));
        inventoryApplicationService.cancel(items);

        verify(inventoryRepository, times(1)).save(inventory);
        org.junit.jupiter.api.Assertions.assertEquals(10, inventory.getTotalStock());
        org.junit.jupiter.api.Assertions.assertEquals(10, inventory.getAvailableStock());
        org.junit.jupiter.api.Assertions.assertEquals(0, inventory.getReservedStock());
    }

    @Test
    void cancel_withNonExistingSku_shouldThrowException() {
        when(inventoryRepository.findBySku("A100")).thenReturn(java.util.Optional.empty());

        List<InventoryItemRequest> items = List.of(new InventoryItemRequest("A100", 5));
        assertThrows(IllegalArgumentException.class, () -> 
            inventoryApplicationService.cancel(items)
        );
    }
}
