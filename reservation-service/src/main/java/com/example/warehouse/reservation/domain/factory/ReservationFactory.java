package com.example.warehouse.reservation.domain.factory;

import com.example.warehouse.reservation.domain.model.Reservation;
import java.util.Map;

public interface ReservationFactory {
    Reservation create(String orderId, Map<String, Integer> items);
}
