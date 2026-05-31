package com.example.warehouse.reservation.infrastructure.repository;

import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationItem;
import com.example.warehouse.reservation.domain.repository.ReservationRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ReservationRepositoryAdapter implements ReservationRepositoryPort {

    private final JpaReservationRepository jpaReservationRepository;

    public ReservationRepositoryAdapter(JpaReservationRepository jpaReservationRepository) {
        this.jpaReservationRepository = jpaReservationRepository;
    }

    @Override
    public Optional<Reservation> findById(String id) {
        return jpaReservationRepository.findById(id)
                .map(entity -> {
                    Reservation domain = new Reservation();
                    domain.setId(entity.getId());
                    domain.setOrderId(entity.getOrderId());
                    domain.setStatus(entity.getStatus());
                    domain.setCreatedAt(entity.getCreatedAt());

                    List<ReservationItem> domainItems = entity.getItems().stream()
                            .map(itemEntity -> new ReservationItem(
                                    itemEntity.getId(),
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
        ReservationEntity entity = new ReservationEntity(
                reservation.getId(),
                reservation.getOrderId(),
                reservation.getStatus(),
                reservation.getCreatedAt()
        );

        List<ReservationItemEntity> itemEntities = reservation.getItems().stream()
                .map(domainItem -> new ReservationItemEntity(
                        domainItem.getId(),
                        domainItem.getSku(),
                        domainItem.getQuantity(),
                        entity
                ))
                .toList();
        entity.setItems(itemEntities);

        jpaReservationRepository.save(entity);
    }
}
