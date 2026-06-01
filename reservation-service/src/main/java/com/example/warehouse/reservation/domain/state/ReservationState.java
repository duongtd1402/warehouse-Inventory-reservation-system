package com.example.warehouse.reservation.domain.state;

import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationStatus;

public interface ReservationState {
    void confirm(Reservation reservation);
    void cancel(Reservation reservation);
    ReservationStatus getStatus();
}
