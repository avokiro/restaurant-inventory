-- Run once as the database administrator after Flyway has finished.
CREATE ROLE inventory_operator;
CREATE ROLE inventory_reader;

GRANT USAGE ON SCHEMA public TO inventory_operator, inventory_reader;
GRANT SELECT ON products, deliveries, delivery_items, dishes, ingredients,
    orders, order_items, withdrawals TO inventory_operator, inventory_reader;
GRANT INSERT ON products, deliveries, delivery_items, dishes, ingredients,
    orders, order_items, withdrawals TO inventory_operator;
GRANT UPDATE (remaining_quantity) ON delivery_items TO inventory_operator;
GRANT USAGE ON SEQUENCE products_id_seq, dishes_id_seq TO inventory_operator;
