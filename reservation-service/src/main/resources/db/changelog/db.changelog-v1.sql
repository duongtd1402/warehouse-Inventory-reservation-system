--liquibase formatted sql
--changeset duongtd:1-create-reservation-tables
CREATE TABLE reservations (
    id VARCHAR(50) PRIMARY KEY,
    order_id VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE reservation_items (
    id BIGSERIAL PRIMARY KEY,
    reservation_id VARCHAR(50) NOT NULL,
    sku VARCHAR(50) NOT NULL,
    quantity INT NOT NULL,
    FOREIGN KEY (reservation_id) REFERENCES reservations(id)
);

CREATE INDEX idx_reservations_order_id ON reservations(order_id);
