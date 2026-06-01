package com.example.warehouse.reservation.domain.model;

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

    public void confirm() {
        if (state == null) {
            throw new IllegalStateException("Reservation state is not initialized.");
        }
        state.confirm(this);
    }

    public void cancel() {
        if (state == null) {
            throw new IllegalStateException("Reservation state is not initialized.");
        }
        state.cancel(this);
    }

    public ReservationStatus getStatus() {
        return state != null ? state.getStatus() : null;
    }

    public void setStatus(ReservationStatus status) {
        if (status == null) return;
        switch (status) {
            case PENDING -> this.state = PendingState.INSTANCE;
            case CONFIRMED -> this.state = ConfirmedState.INSTANCE;
            case CANCELLED -> this.state = CancelledState.INSTANCE;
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
