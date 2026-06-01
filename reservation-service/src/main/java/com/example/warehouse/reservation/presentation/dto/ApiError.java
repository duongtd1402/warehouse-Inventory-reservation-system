package com.example.warehouse.reservation.presentation.dto;

public record ApiError(
    String code,
    String message,
    Object details
) {}
