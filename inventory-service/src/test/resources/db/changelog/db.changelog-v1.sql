--liquibase formatted sql
--changeset duongtd:1-create-inventory-tables
CREATE TABLE products (
    sku VARCHAR(50) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT
);

CREATE TABLE inventory (
    sku VARCHAR(50) PRIMARY KEY,
    total_stock INT NOT NULL DEFAULT 0,
    available_stock INT NOT NULL DEFAULT 0,
    reserved_stock INT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    FOREIGN KEY (sku) REFERENCES products(sku),
    CONSTRAINT chk_total_stock CHECK (total_stock >= 0),
    CONSTRAINT chk_available_stock CHECK (available_stock >= 0),
    CONSTRAINT chk_reserved_stock CHECK (reserved_stock >= 0)
);
--rollback DROP TABLE inventory;
--rollback DROP TABLE products;
