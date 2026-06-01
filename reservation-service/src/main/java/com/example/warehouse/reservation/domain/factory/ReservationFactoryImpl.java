package com.example.warehouse.reservation.domain.factory;

import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationItem;
import com.example.warehouse.reservation.domain.model.ReservationStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ReservationFactoryImpl implements ReservationFactory {

    @Override
    public Reservation create(String orderId, Map<String, Integer> items) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("OrderId cannot be null or empty.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Reservation must contain at least one item.");
        }

        Reservation reservation = new Reservation();
        reservation.setId(UUID.randomUUID().toString());
        reservation.setOrderId(orderId);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCreatedAt(LocalDateTime.now());

        List<ReservationItem> reservationItems = items.entrySet().stream()
                .map(entry -> {
                    String sku = entry.getKey();
                    int qty = entry.getValue();
                    if (sku == null || sku.isBlank()) {
                        throw new IllegalArgumentException("SKU cannot be null or empty.");
                    }
                    if (qty <= 0) {
                        throw new IllegalArgumentException("Quantity must be greater than zero.");
                    }
                    return new ReservationItem(sku, qty, reservation);
                })
                .toList();

        reservation.setItems(reservationItems);
        return reservation;
    }
}
