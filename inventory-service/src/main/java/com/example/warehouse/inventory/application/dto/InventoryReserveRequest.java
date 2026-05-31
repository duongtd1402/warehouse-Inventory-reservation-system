package com.example.warehouse.inventory.application.dto;

import java.util.List;

public class InventoryReserveRequest {
    private String reservationId;
    private List<InventoryItemRequest> items;

    public InventoryReserveRequest() {}

    public InventoryReserveRequest(String reservationId, List<InventoryItemRequest> items) {
        this.reservationId = reservationId;
        this.items = items;
    }

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public List<InventoryItemRequest> getItems() {
        return items;
    }

    public void setItems(List<InventoryItemRequest> items) {
        this.items = items;
    }
}
