package com.example.warehouse.reservation.presentation.controller;

import com.example.warehouse.reservation.application.dto.InventoryStockDto;
import com.example.warehouse.reservation.application.service.ReservationApplicationService;
import com.example.warehouse.reservation.domain.model.Reservation;
import com.example.warehouse.reservation.domain.model.ReservationItem;
import com.example.warehouse.reservation.domain.model.ReservationStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ReservationApplicationService reservationService;

    @Test
    void reserve_withValidInput_shouldReturn201AndSuccessEnvelope() throws Exception {
        when(reservationService.reserve(anyString(), anyMap())).thenReturn("RES-123");

        String requestJson = """
                {
                    "orderId": "ORD-1200",
                    "items": [
                        { "sku": "A100", "quantity": 5 }
                    ]
                }
                """;

        mockMvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.reservationId").value("RES-123"))
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.error").isEmpty());
    }

    @Test
    void reserve_withInvalidInput_shouldReturn400AndValidationDetails() throws Exception {
        String requestJson = """
                {
                    "orderId": "",
                    "items": []
                }
                """;

        mockMvc.perform(post("/api/v1/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.error.message").value("Input validation failed"))
                .andExpect(jsonPath("$.error.details.orderId").exists())
                .andExpect(jsonPath("$.error.details.items").exists());
    }

    @Test
    void confirm_shouldReturn200AndUpdatedDetails() throws Exception {
        Reservation reservation = new Reservation();
        reservation.setId("e0be634d-0907-45bb-bf53-d0ab5940f78c");
        reservation.setOrderId("ORD-1001");
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setCreatedAt(LocalDateTime.of(2026, 5, 31, 9, 22, 47));
        reservation.setItems(List.of(new ReservationItem("A100", 5, reservation)));

        when(reservationService.getReservation("RES-123")).thenReturn(Optional.of(reservation));

        mockMvc.perform(post("/api/v1/reservations/RES-123/confirm"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("e0be634d-0907-45bb-bf53-d0ab5940f78c"))
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.data.items[0].sku").value("A100"))
                .andExpect(jsonPath("$.data.items[0].quantity").value(5))
                .andExpect(jsonPath("$.error").isEmpty());
    }

    @Test
    void cancel_shouldReturn200AndUpdatedDetails() throws Exception {
        Reservation reservation = new Reservation();
        reservation.setId("e0be634d-0907-45bb-bf53-d0ab5940f78c");
        reservation.setOrderId("ORD-1001");
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setCreatedAt(LocalDateTime.of(2026, 5, 31, 9, 22, 47));
        reservation.setItems(List.of(new ReservationItem("A100", 5, reservation)));

        when(reservationService.getReservation("RES-123")).thenReturn(Optional.of(reservation));

        mockMvc.perform(post("/api/v1/reservations/RES-123/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"))
                .andExpect(jsonPath("$.error").isEmpty());
    }

    @Test
    void getStock_shouldReturn200AndStockDto() throws Exception {
        InventoryStockDto stockDto = new InventoryStockDto("A100", 100, 95, 5);
        when(reservationService.getStock("A100")).thenReturn(stockDto);

        mockMvc.perform(get("/api/v1/inventory/A100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sku").value("A100"))
                .andExpect(jsonPath("$.data.totalStock").value(100))
                .andExpect(jsonPath("$.data.availableStock").value(95))
                .andExpect(jsonPath("$.data.reservedStock").value(5))
                .andExpect(jsonPath("$.error").isEmpty());
    }
}
