package com.example.warehouse.reservation.domain.state;

import com.example.warehouse.reservation.application.client.InventoryClient;
import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationStatus;

public interface ReservationState {
    void confirm(Reservation reservation, InventoryClient inventoryClient);
    void cancel(Reservation reservation, InventoryClient inventoryClient);
    ReservationStatus getStatus();
}
