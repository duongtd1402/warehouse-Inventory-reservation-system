package com.example.warehouse.reservation.domain.model;

public class ReservationItem {
    private String sku;
    private int quantity;
    private Reservation reservation;

    public ReservationItem() {}

    public ReservationItem(String sku, int quantity, Reservation reservation) {
        this.sku = sku;
        this.quantity = quantity;
        this.reservation = reservation;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }
}
