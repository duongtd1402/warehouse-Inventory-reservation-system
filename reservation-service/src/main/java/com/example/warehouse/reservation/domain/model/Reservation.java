package com.example.warehouse.reservation.domain.model;

import com.example.warehouse.reservation.application.client.InventoryClient;
import com.example.warehouse.reservation.domain.state.ReservationState;
import com.example.warehouse.reservation.domain.state.PendingState;
import com.example.warehouse.reservation.domain.state.ConfirmedState;
import com.example.warehouse.reservation.domain.state.CancelledState;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Reservation {
    private String id;
    private String orderId;
    private List<ReservationItem> items = new ArrayList<>();
    private ReservationState state;
    private LocalDateTime createdAt;

    public Reservation() {}

    public void confirm(InventoryClient inventoryClient) {
        if (state == null) {
            throw new IllegalStateException("Reservation state is not initialized.");
        }
        state.confirm(this, inventoryClient);
    }

    public void cancel(InventoryClient inventoryClient) {
        if (state == null) {
            throw new IllegalStateException("Reservation state is not initialized.");
        }
        state.cancel(this, inventoryClient);
    }

    public ReservationStatus getStatus() {
        return state != null ? state.getStatus() : null;
    }

    public void setStatus(ReservationStatus status) {
        if (status == null) return;
        switch (status) {
            case PENDING -> this.state = new PendingState();
            case CONFIRMED -> this.state = new ConfirmedState();
            case CANCELLED -> this.state = new CancelledState();
        }
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public List<ReservationItem> getItems() {
        return items;
    }

    public void setItems(List<ReservationItem> items) {
        this.items = items;
    }

    public ReservationState getState() {
        return state;
    }

    public void setState(ReservationState state) {
        this.state = state;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
