package com.example.warehouse.reservation.application.service;

import com.example.warehouse.reservation.application.client.InventoryClient;
import com.example.warehouse.reservation.domain.factory.ReservationFactory;
import com.example.warehouse.reservation.domain.factory.ReservationFactoryImpl;
import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationItem;
import com.example.warehouse.reservation.domain.model.ReservationStatus;
import com.example.warehouse.reservation.domain.repository.ReservationRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationApplicationServiceTest {

    @Mock
    private ReservationRepositoryPort reservationRepository;

    @Mock
    private InventoryClient inventoryClient;

    @Spy
    private ReservationFactory reservationFactory = new ReservationFactoryImpl();

    @InjectMocks
    private ReservationApplicationService reservationApplicationService;

    @Test
    void reserve_withValidInputs_shouldCreatePendingReservationAndCallInventory() {
        Map<String, Integer> items = Map.of("A100", 5);

        String id = reservationApplicationService.reserve("ORD-1001", items);

        assertNotNull(id);
        
        // Capture saved reservation
        ArgumentCaptor<Reservation> captor = ArgumentCaptor.forClass(Reservation.class);
        verify(reservationRepository, atLeastOnce()).save(captor.capture());
        
        Reservation savedReservation = captor.getAllValues().get(0);
        assertEquals("ORD-1001", savedReservation.getOrderId());
        assertEquals(ReservationStatus.PENDING, savedReservation.getStatus());
        assertEquals(1, savedReservation.getItems().size());

        verify(inventoryClient, times(1)).reserve(eq(savedReservation.getId()), any());
    }

    @Test
    void reserve_whenInventoryCallFails_shouldCancelReservationForTracking() {
        Map<String, Integer> items = Map.of("A100", 5);

        doThrow(new RuntimeException("Out of stock")).when(inventoryClient).reserve(anyString(), anyList());

        // Mock findById to return a pending reservation so markAsCancelled can locate it
        Reservation pendingReservation = new Reservation();
        pendingReservation.setId("RES-1");
        pendingReservation.setOrderId("ORD-1001");
        pendingReservation.setStatus(ReservationStatus.PENDING);
        when(reservationRepository.findById(anyString())).thenReturn(Optional.of(pendingReservation));

        // Exception is rethrown
        assertThrows(RuntimeException.class, () -> reservationApplicationService.reserve("ORD-1001", items));

        // State was cancelled for tracking
        ArgumentCaptor<Reservation> captor = ArgumentCaptor.forClass(Reservation.class);
        verify(reservationRepository, atLeastOnce()).save(captor.capture());
        
        // Find the cancellation save
        Optional<Reservation> cancelledSave = captor.getAllValues().stream()
                .filter(r -> r.getStatus() == ReservationStatus.CANCELLED)
                .findFirst();
        assertTrue(cancelledSave.isPresent());
    }

    @Test
    void confirm_fromPending_shouldSucceed() {
        Reservation reservation = new Reservation();
        reservation.setId("RES-1");
        reservation.setOrderId("ORD-1");
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setItems(List.of(new ReservationItem("A100", 5, reservation)));

        when(reservationRepository.findById("RES-1")).thenReturn(Optional.of(reservation));

        reservationApplicationService.confirm("RES-1");

        assertEquals(ReservationStatus.CONFIRMED, reservation.getStatus());
        verify(inventoryClient, times(1)).confirm(any());
        verify(reservationRepository, times(1)).save(reservation);
    }

    @Test
    void cancel_fromPending_shouldSucceed() {
        Reservation reservation = new Reservation();
        reservation.setId("RES-1");
        reservation.setOrderId("ORD-1");
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setItems(List.of(new ReservationItem("A100", 5, reservation)));

        when(reservationRepository.findById("RES-1")).thenReturn(Optional.of(reservation));

        reservationApplicationService.cancel("RES-1");

        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
        verify(inventoryClient, times(1)).cancel(any());
        verify(reservationRepository, times(1)).save(reservation);
    }

    @Test
    void cancel_fromConfirmed_shouldThrowIllegalStateException() {
        Reservation reservation = new Reservation();
        reservation.setId("RES-1");
        reservation.setOrderId("ORD-1");
        reservation.setStatus(ReservationStatus.CONFIRMED);

        when(reservationRepository.findById("RES-1")).thenReturn(Optional.of(reservation));

        assertThrows(IllegalStateException.class, () -> reservationApplicationService.cancel("RES-1"));
        verifyNoInteractions(inventoryClient);
    }
}
