package com.example.warehouse.reservation.application.dto;

import java.util.List;

public class ReserveRequest {
    private String orderId;
    private List<ItemRequest> items;

    public ReserveRequest() {}

    public ReserveRequest(String orderId, List<ItemRequest> items) {
        this.orderId = orderId;
        this.items = items;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public List<ItemRequest> getItems() {
        return items;
    }

    public void setItems(List<ItemRequest> items) {
        this.items = items;
    }
}
