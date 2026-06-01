package com.example.warehouse.reservation.infrastructure.repository;

import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationItem;
import com.example.warehouse.reservation.domain.model.ReservationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservationRepositoryAdapterTest {

    private JpaReservationRepository jpaReservationRepository;
    private ReservationRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        jpaReservationRepository = mock(JpaReservationRepository.class);
        adapter = new ReservationRepositoryAdapter(jpaReservationRepository);
    }

    @Test
    void save_shouldMapDomainToEntityPerfectly() {
        Reservation reservation = new Reservation();
        reservation.setId(UUID.randomUUID().toString());
        reservation.setOrderId("ORD-100");
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCreatedAt(LocalDateTime.now());
        
        ReservationItem item = new ReservationItem("A100", 5, reservation);
        reservation.setItems(List.of(item));

        adapter.save(reservation);

        ArgumentCaptor<ReservationEntity> captor = ArgumentCaptor.forClass(ReservationEntity.class);
        verify(jpaReservationRepository, times(1)).save(captor.capture());

        ReservationEntity savedEntity = captor.getValue();
        assertEquals(UUID.fromString(reservation.getId()), savedEntity.getId());
        assertEquals("ORD-100", savedEntity.getOrderId());
        assertEquals(ReservationStatus.PENDING, savedEntity.getStatus());
        assertEquals(1, savedEntity.getItems().size());
        assertEquals("A100", savedEntity.getItems().get(0).getSku());
        assertEquals(5, savedEntity.getItems().get(0).getQuantity());
        assertEquals(savedEntity, savedEntity.getItems().get(0).getReservation());
    }

    @Test
    void findById_shouldMapEntityToDomainPerfectly() {
        UUID uuid = UUID.randomUUID();
        ReservationEntity entity = new ReservationEntity(uuid, "ORD-200", ReservationStatus.CONFIRMED, LocalDateTime.now());
        entity.setItems(List.of(new ReservationItemEntity(entity, "B200", 10)));

        when(jpaReservationRepository.findById(uuid)).thenReturn(Optional.of(entity));

        Optional<Reservation> result = adapter.findById(uuid.toString());

        assertTrue(result.isPresent());
        Reservation domain = result.get();
        assertEquals(uuid.toString(), domain.getId());
        assertEquals("ORD-200", domain.getOrderId());
        assertEquals(ReservationStatus.CONFIRMED, domain.getStatus());
        assertEquals(1, domain.getItems().size());
        assertEquals("B200", domain.getItems().get(0).getSku());
        assertEquals(10, domain.getItems().get(0).getQuantity());
    }
}
