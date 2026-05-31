package com.example.warehouse.reservation.domain.repository;

import com.example.warehouse.reservation.domain.model.Reservation;
import java.util.Optional;

public interface ReservationRepositoryPort {
    Optional<Reservation> findById(String id);
    void save(Reservation reservation);
}
