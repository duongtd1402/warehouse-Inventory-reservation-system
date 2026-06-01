--liquibase formatted sql
--changeset duongtd:1-create-reservation-tables
CREATE TABLE reservations (
    id UUID PRIMARY KEY,
    order_id VARCHAR(50) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE reservation_items (
    reservation_id UUID NOT NULL,
    sku VARCHAR(50) NOT NULL,
    quantity INT NOT NULL,
    PRIMARY KEY (reservation_id, sku),
    FOREIGN KEY (reservation_id) REFERENCES reservations(id) ON DELETE CASCADE,
    CONSTRAINT chk_quantity CHECK (quantity > 0)
);

CREATE INDEX idx_reservations_order_id ON reservations(order_id);
--rollback DROP INDEX idx_reservations_order_id;
--rollback DROP TABLE reservation_items;
--rollback DROP TABLE reservations;
