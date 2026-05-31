package com.example.warehouse.reservation.presentation.controller;

import com.example.warehouse.reservation.application.dto.ReserveRequest;
import com.example.warehouse.reservation.application.dto.ReserveResponse;
import com.example.warehouse.reservation.application.service.ReservationApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class ReservationController {

    private final ReservationApplicationService reservationService;

    public ReservationController(ReservationApplicationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping("/reservations")
    public ResponseEntity<ReserveResponse> reserve(@RequestBody ReserveRequest request) {
        Map<String, Integer> itemsMap = request.getItems().stream()
                .collect(Collectors.toMap(
                        com.example.warehouse.reservation.application.dto.ItemRequest::getSku,
                        com.example.warehouse.reservation.application.dto.ItemRequest::getQuantity
                ));

        String reservationId = reservationService.reserve(request.getOrderId(), itemsMap);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ReserveResponse(reservationId, "PENDING"));
    }

    @PostMapping("/reservations/{id}/confirm")
    public ResponseEntity<Void> confirm(@PathVariable("id") String id) {
        reservationService.confirm(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reservations/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable("id") String id) {
        reservationService.cancel(id);
        return ResponseEntity.ok().build();
    }

    @org.springframework.web.bind.annotation.GetMapping("/api/v1/reservations/{id}")
    public ResponseEntity<ReservationDetailsDto> getReservation(@PathVariable("id") String id) {
        com.example.warehouse.reservation.domain.model.Reservation reservation = reservationService.getReservation(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found with ID: " + id));

        List<ReservationItemDto> itemDtos = reservation.getItems().stream()
                .map(item -> new ReservationItemDto(item.getSku(), item.getQuantity()))
                .toList();

        ReservationDetailsDto response = new ReservationDetailsDto(
                reservation.getId(),
                reservation.getOrderId(),
                reservation.getStatus().name(),
                reservation.getCreatedAt(),
                itemDtos
        );
        return ResponseEntity.ok(response);
    }

    @org.springframework.web.bind.annotation.GetMapping("/api/v1/inventory/{sku}")
    public ResponseEntity<com.example.warehouse.reservation.application.dto.InventoryStockDto> getStock(@PathVariable("sku") String sku) {
        com.example.warehouse.reservation.application.dto.InventoryStockDto stock = reservationService.getStock(sku);
        return ResponseEntity.ok(stock);
    }

    // Response records for the public API
    public record ReservationItemDto(String sku, int quantity) {}
    public record ReservationDetailsDto(String id, String orderId, String status, java.time.LocalDateTime createdAt, List<ReservationItemDto> items) {}
}
