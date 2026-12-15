-- Годные остатки и закупка
SELECT p.name, p.unit_of_measure, coalesce(sum(i.remaining_quantity), 0) AS available,
       greatest(p.target_quantity - coalesce(sum(i.remaining_quantity), 0), 0) AS purchase
FROM products p
LEFT JOIN delivery_items i ON i.product_id = p.id AND i.expires_at > now()
GROUP BY p.id ORDER BY p.name;

-- Просрочка и ближайшие 48 часов
SELECT d.number, p.name, i.remaining_quantity, i.expires_at, i.expires_at - now() AS time_left
FROM delivery_items i
JOIN deliveries d ON d.id = i.delivery_id
JOIN products p ON p.id = i.product_id
WHERE i.remaining_quantity > 0 AND i.expires_at <= now() + interval '48 hours'
ORDER BY i.expires_at;

-- Дефицит на одну порцию
WITH available AS (
    SELECT product_id, sum(remaining_quantity) AS quantity
    FROM delivery_items WHERE expires_at > now() GROUP BY product_id
)
SELECT d.name AS dish, p.name AS product, r.amount - coalesce(a.quantity, 0) AS missing
FROM ingredients r
JOIN dishes d ON d.id = r.dish_id
JOIN products p ON p.id = r.product_id
LEFT JOIN available a ON a.product_id = r.product_id
WHERE r.amount > coalesce(a.quantity, 0);

-- Путь от заказа к поставке
SELECT w.order_id, d.number, p.name, i.id AS batch, w.amount, p.unit_of_measure
FROM withdrawals w
JOIN delivery_items i ON i.id = w.item_id
JOIN products p ON p.id = i.product_id
JOIN deliveries d ON d.id = i.delivery_id
ORDER BY w.order_id, p.name, i.expires_at;

-- Нарушения баланса партий
SELECT i.id, i.received_quantity, i.remaining_quantity, coalesce(sum(w.amount), 0) AS used
FROM delivery_items i
LEFT JOIN withdrawals w ON w.item_id = i.id
GROUP BY i.id
HAVING i.received_quantity <> i.remaining_quantity + coalesce(sum(w.amount), 0);
