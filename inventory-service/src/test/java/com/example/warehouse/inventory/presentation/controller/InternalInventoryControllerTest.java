package com.example.warehouse.inventory.presentation.controller;

import com.example.warehouse.inventory.application.service.InventoryApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InternalInventoryController.class)
class InternalInventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventoryApplicationService inventoryApplicationService;

    @Test
    void reserve_withInvalidRequest_shouldReturn400() throws Exception {
        String invalidRequestJson = """
                {
                    "reservationId": "",
                    "items": []
                }
                """;

        mockMvc.perform(post("/api/internal/inventory/reserve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequestJson))
                .andExpect(status().isBadRequest());
    }
}
