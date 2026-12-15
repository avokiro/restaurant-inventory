ALTER TABLE products DROP CONSTRAINT uc_products_name;
DROP INDEX idx_product_name;

CREATE UNIQUE INDEX idx_product_name ON products (LOWER(name));
