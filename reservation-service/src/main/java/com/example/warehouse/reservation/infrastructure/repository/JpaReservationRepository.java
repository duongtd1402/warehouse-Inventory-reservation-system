package com.example.warehouse.reservation.infrastructure.repository;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaReservationRepository extends JpaRepository<ReservationEntity, String> {
}
