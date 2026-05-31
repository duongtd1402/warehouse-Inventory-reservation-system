package com.example.warehouse.reservation.infrastructure.client;

import com.example.warehouse.reservation.application.client.InventoryClient;
import com.example.warehouse.reservation.domain.model.ReservationItem;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class SpringRestClientInventoryAdapter implements InventoryClient {

    private final RestClient restClient;

    public SpringRestClientInventoryAdapter(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public void reserve(String reservationId, List<ReservationItem> items) {
        List<ItemDto> itemDtos = items.stream()
                .map(item -> new ItemDto(item.getSku(), item.getQuantity()))
                .toList();

        ReserveRequest request = new ReserveRequest(reservationId, itemDtos);

        restClient.post()
                .uri("/api/internal/inventory/reserve")
                .body(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, resp) -> {
                    throw new RuntimeException("Inventory reservation failed with status " + resp.getStatusCode());
                })
                .toBodilessEntity();
    }

    @Override
    public void confirm(List<ReservationItem> items) {
        List<ItemDto> itemDtos = items.stream()
                .map(item -> new ItemDto(item.getSku(), item.getQuantity()))
                .toList();

        restClient.post()
                .uri("/api/internal/inventory/confirm")
                .body(itemDtos)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, resp) -> {
                    throw new RuntimeException("Inventory confirmation failed with status " + resp.getStatusCode());
                })
                .toBodilessEntity();
    }

    @Override
    public void cancel(List<ReservationItem> items) {
        List<ItemDto> itemDtos = items.stream()
                .map(item -> new ItemDto(item.getSku(), item.getQuantity()))
                .toList();

        restClient.post()
                .uri("/api/internal/inventory/cancel")
                .body(itemDtos)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, resp) -> {
                    throw new RuntimeException("Inventory cancellation failed with status " + resp.getStatusCode());
                })
                .toBodilessEntity();
    }

    @Override
    public com.example.warehouse.reservation.application.dto.InventoryStockDto getStock(String sku) {
        try {
            return restClient.get()
                    .uri("/api/internal/inventory/" + sku)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, resp) -> {
                        throw new RuntimeException("Fetching stock failed with status " + resp.getStatusCode());
                    })
                    .body(com.example.warehouse.reservation.application.dto.InventoryStockDto.class);
        } catch (Exception e) {
            throw new RuntimeException("Error communicating with Inventory Service: " + e.getMessage(), e);
        }
    }

    // Helper structures for serialization
    private record ItemDto(String sku, int quantity) {}
    private record ReserveRequest(String reservationId, List<ItemDto> items) {}
}
