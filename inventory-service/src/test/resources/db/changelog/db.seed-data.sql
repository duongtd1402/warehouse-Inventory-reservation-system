--liquibase formatted sql
--changeset duongtd:2-seed-inventory-data
INSERT INTO products (sku, name, description) VALUES ('A100', 'A100', 'Gaming laptop with RTX 4080');
INSERT INTO products (sku, name, description) VALUES ('B200', 'B200', 'Mechanical keyboard with blue switches');

INSERT INTO inventory (sku, total_stock, available_stock, reserved_stock, version) VALUES ('A100', 100, 100, 0, 0);
INSERT INTO inventory (sku, total_stock, available_stock, reserved_stock, version) VALUES ('B200', 50, 50, 0, 0);
--rollback DELETE FROM inventory WHERE sku IN ('A100', 'B200');
--rollback DELETE FROM products WHERE sku IN ('A100', 'B200');
