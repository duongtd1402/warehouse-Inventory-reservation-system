package com.example.warehouse.reservation.domain.state;

import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationStatus;

public class PendingState implements ReservationState {
    public static final PendingState INSTANCE = new PendingState();

    private PendingState() {}

    @Override
    public void confirm(Reservation reservation) {
        reservation.setState(ConfirmedState.INSTANCE);
    }

    @Override
    public void cancel(Reservation reservation) {
        reservation.setState(CancelledState.INSTANCE);
    }

    @Override
    public ReservationStatus getStatus() {
        return ReservationStatus.PENDING;
    }
}
