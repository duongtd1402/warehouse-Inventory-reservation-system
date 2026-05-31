package com.example.warehouse.reservation.domain.state;

import com.example.warehouse.reservation.application.client.InventoryClient;
import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationStatus;

public class PendingState implements ReservationState {

    @Override
    public void confirm(Reservation reservation, InventoryClient inventoryClient) {
        inventoryClient.confirm(reservation.getItems());
        reservation.setState(new ConfirmedState());
    }

    @Override
    public void cancel(Reservation reservation, InventoryClient inventoryClient) {
        inventoryClient.cancel(reservation.getItems());
        reservation.setState(new CancelledState());
    }

    @Override
    public ReservationStatus getStatus() {
        return ReservationStatus.PENDING;
    }
}
