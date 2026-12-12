ALTER TABLE deliveries
    ALTER COLUMN number SET NOT NULL,
    ALTER COLUMN created_at SET NOT NULL,
    ADD CONSTRAINT ck_deliveries_positive_number CHECK (number > 0);

ALTER TABLE delivery_items
    ALTER COLUMN received_quantity SET NOT NULL,
    ALTER COLUMN remaining_quantity SET NOT NULL,
    ALTER COLUMN expires_at SET NOT NULL,
    ADD CONSTRAINT ck_delivery_items_received_quantity
        CHECK (received_quantity > 0 AND received_quantity < 'Infinity'::numeric),
    ADD CONSTRAINT ck_delivery_items_remaining_quantity
        CHECK (remaining_quantity BETWEEN 0 AND received_quantity);

ALTER TABLE products
    ALTER COLUMN name SET NOT NULL,
    ALTER COLUMN unit_of_measure SET NOT NULL,
    ADD CONSTRAINT ck_products_name_not_blank CHECK (name ~ '[^[:space:]]');
