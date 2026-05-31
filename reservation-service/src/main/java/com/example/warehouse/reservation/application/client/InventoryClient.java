package com.example.warehouse.reservation.application.client;

import com.example.warehouse.reservation.application.dto.InventoryStockDto;
import com.example.warehouse.reservation.domain.model.ReservationItem;
import java.util.List;

public interface InventoryClient {
    void reserve(String reservationId, List<ReservationItem> items);
    void confirm(List<ReservationItem> items);
    void cancel(List<ReservationItem> items);
    InventoryStockDto getStock(String sku);
}
