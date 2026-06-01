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

--changeset duongtd:2-seed-inventory-data
INSERT INTO products (sku, name, description) VALUES ('A100', 'A100', 'Gaming laptop with RTX 4080');
INSERT INTO products (sku, name, description) VALUES ('B200', 'B200', 'Mechanical keyboard with blue switches');

INSERT INTO inventory (sku, total_stock, available_stock, reserved_stock, version) VALUES ('A100', 100, 100, 0, 0);
INSERT INTO inventory (sku, total_stock, available_stock, reserved_stock, version) VALUES ('B200', 50, 50, 0, 0);
