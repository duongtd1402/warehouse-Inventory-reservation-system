package com.example.warehouse.reservation.presentation.controller;

import com.example.warehouse.reservation.application.dto.ReserveRequest;
import com.example.warehouse.reservation.application.dto.ReserveResponse;
import com.example.warehouse.reservation.application.service.ReservationApplicationService;
import com.example.warehouse.reservation.presentation.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
public class ReservationController {

    private final ReservationApplicationService reservationService;

    public ReservationController(ReservationApplicationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping("/reservations")
    public ResponseEntity<ApiResponse<ReserveResponse>> reserve(@Valid @RequestBody ReserveRequest request) {
        Map<String, Integer> itemsMap = request.items().stream()
                .collect(Collectors.toMap(
                        com.example.warehouse.reservation.application.dto.ItemRequest::sku,
                        com.example.warehouse.reservation.application.dto.ItemRequest::quantity
                ));

        String reservationId = reservationService.reserve(request.orderId(), itemsMap);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(new ReserveResponse(reservationId, "PENDING")));
    }

    @PostMapping("/reservations/{id}/confirm")
    public ResponseEntity<ApiResponse<ReservationDetailsDto>> confirm(@PathVariable("id") String id) {
        reservationService.confirm(id);
        com.example.warehouse.reservation.domain.model.Reservation reservation = reservationService.getReservation(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found with ID: " + id));
        return ResponseEntity.ok(ApiResponse.success(mapToDetailsDto(reservation)));
    }

    @PostMapping("/reservations/{id}/cancel")
    public ResponseEntity<ApiResponse<ReservationDetailsDto>> cancel(@PathVariable("id") String id) {
        reservationService.cancel(id);
        com.example.warehouse.reservation.domain.model.Reservation reservation = reservationService.getReservation(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found with ID: " + id));
        return ResponseEntity.ok(ApiResponse.success(mapToDetailsDto(reservation)));
    }

    @GetMapping("/reservations/{id}")
    public ResponseEntity<ApiResponse<ReservationDetailsDto>> getReservation(@PathVariable("id") String id) {
        com.example.warehouse.reservation.domain.model.Reservation reservation = reservationService.getReservation(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found with ID: " + id));
        return ResponseEntity.ok(ApiResponse.success(mapToDetailsDto(reservation)));
    }

    @GetMapping("/inventory/{sku}")
    public ResponseEntity<ApiResponse<com.example.warehouse.reservation.application.dto.InventoryStockDto>> getStock(@PathVariable("sku") String sku) {
        com.example.warehouse.reservation.application.dto.InventoryStockDto stock = reservationService.getStock(sku);
        return ResponseEntity.ok(ApiResponse.success(stock));
    }

    private ReservationDetailsDto mapToDetailsDto(com.example.warehouse.reservation.domain.model.Reservation reservation) {
        List<ReservationItemDto> itemDtos = reservation.getItems().stream()
                .map(item -> new ReservationItemDto(item.getSku(), item.getQuantity()))
                .toList();
        return new ReservationDetailsDto(
                reservation.getId(),
                reservation.getOrderId(),
                reservation.getStatus().name(),
                reservation.getCreatedAt(),
                itemDtos
        );
    }

    // Response records for the public API
    public record ReservationItemDto(String sku, int quantity) {}
    public record ReservationDetailsDto(String id, String orderId, String status, java.time.LocalDateTime createdAt, List<ReservationItemDto> items) {}
}
