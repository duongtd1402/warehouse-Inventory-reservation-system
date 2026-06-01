package com.example.warehouse.reservation.infrastructure.repository;

import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationItem;
import com.example.warehouse.reservation.domain.repository.ReservationRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ReservationRepositoryAdapter implements ReservationRepositoryPort {

    private final JpaReservationRepository jpaReservationRepository;

    public ReservationRepositoryAdapter(JpaReservationRepository jpaReservationRepository) {
        this.jpaReservationRepository = jpaReservationRepository;
    }

    @Override
    public Optional<Reservation> findById(String id) {
        UUID uuid;
        try {
            uuid = UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }

        return jpaReservationRepository.findById(uuid)
                .map(entity -> {
                    Reservation domain = new Reservation();
                    domain.setId(entity.getId().toString());
                    domain.setOrderId(entity.getOrderId());
                    domain.setStatus(entity.getStatus());
                    domain.setCreatedAt(entity.getCreatedAt());

                    List<ReservationItem> domainItems = entity.getItems().stream()
                            .map(itemEntity -> new ReservationItem(
                                    itemEntity.getSku(),
                                    itemEntity.getQuantity(),
                                    domain
                            ))
                            .toList();
                    domain.setItems(domainItems);
                    return domain;
                });
    }

    @Override
    public void save(Reservation reservation) {
        UUID uuid = UUID.fromString(reservation.getId());

        Optional<ReservationEntity> existingEntityOpt = jpaReservationRepository.findById(uuid);

        if (existingEntityOpt.isPresent()) {
            // OPTIMIZED UPDATE FLOW (CONFIRM / CANCEL)
            ReservationEntity existingEntity = existingEntityOpt.get();
            existingEntity.setStatus(reservation.getStatus()); // Only update status, preserving the items collection
            jpaReservationRepository.save(existingEntity);
        } else {
            // CREATION FLOW
            ReservationEntity entity = new ReservationEntity(
                    uuid,
                    reservation.getOrderId(),
                    reservation.getStatus(),
                    reservation.getCreatedAt()
            );

            List<ReservationItemEntity> itemEntities = reservation.getItems().stream()
                    .map(domainItem -> new ReservationItemEntity(
                            entity,
                            domainItem.getSku(),
                            domainItem.getQuantity()
                    ))
                    .toList();
            entity.setItems(itemEntities);

            jpaReservationRepository.save(entity);
        }
    }
}
