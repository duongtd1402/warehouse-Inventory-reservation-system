package com.example.warehouse.reservation.application.service;

import com.example.warehouse.reservation.application.client.InventoryClient;
import com.example.warehouse.reservation.domain.factory.ReservationFactory;
import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.repository.ReservationRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class ReservationApplicationService {

    private final ReservationRepositoryPort reservationRepository;
    private final InventoryClient inventoryClient;
    private final ReservationFactory reservationFactory;

    public ReservationApplicationService(ReservationRepositoryPort reservationRepository, InventoryClient inventoryClient, ReservationFactory reservationFactory) {
        this.reservationRepository = reservationRepository;
        this.inventoryClient = inventoryClient;
        this.reservationFactory = reservationFactory;
    }

    /**
     * Creates a new reservation and requests stock reservation from the Inventory Service.
     * Uses Propagation.REQUIRES_NEW to ensure the reservation is committed as PENDING before
     * calling the external service, allowing us to track failed/cancelled attempts.
     */
    public String reserve(String orderId, Map<String, Integer> items) {
        // Step 1: Create and save reservation as PENDING in a separate transaction
        Reservation reservation = createPendingReservation(orderId, items);

        try {
            // Step 2: Call external Inventory Service to reserve the stock
            inventoryClient.reserve(reservation.getId(), reservation.getItems());
            return reservation.getId();
        } catch (Exception e) {
            // Step 3: Compensating action - mark reservation as CANCELLED for tracking
            markAsCancelled(reservation.getId());
            throw e;
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Reservation createPendingReservation(String orderId, Map<String, Integer> items) {
        Reservation reservation = reservationFactory.create(orderId, items);
        reservationRepository.save(reservation);
        return reservation;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markAsCancelled(String reservationId) {
        reservationRepository.findById(reservationId).ifPresent(reservation -> {
            reservation.setStatus(com.example.warehouse.reservation.domain.model.ReservationStatus.CANCELLED);
            reservationRepository.save(reservation);
        });
    }

    @Transactional
    public void confirm(String reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationId));
        
        // State Pattern delegation (pure domain logic)
        reservation.confirm();
        
        // Invoke external client
        inventoryClient.confirm(reservation.getItems());
        
        reservationRepository.save(reservation);
    }

    @Transactional
    public void cancel(String reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationId));
        
        // State Pattern delegation (pure domain logic)
        reservation.cancel();
        
        // Invoke external client
        inventoryClient.cancel(reservation.getItems());
        
        reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<Reservation> getReservation(String id) {
        return reservationRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public com.example.warehouse.reservation.application.dto.InventoryStockDto getStock(String sku) {
        return inventoryClient.getStock(sku);
    }
}
