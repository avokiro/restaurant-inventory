package io.github.avokiro.restaurantinventory.order.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "orders")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Order {
    @Id
    @Getter
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @CreationTimestamp
    @Column(nullable = false)
    Instant createdAt;

    @ElementCollection
    @CollectionTable(name = "order_items", joinColumns = @JoinColumn(name = "order_id"))
    @MapKeyColumn(name = "dish_id")
    @Column(name = "portions", nullable = false)
    Map<Integer, Integer> items;

    @ElementCollection
    @CollectionTable(name = "withdrawals", joinColumns = @JoinColumn(name = "order_id"))
    @MapKeyColumn(name = "item_id")
    @Column(name = "amount", nullable = false)
    Map<UUID, BigDecimal> withdrawals;

    public static Order create(Map<Integer, Integer> items, Map<UUID, BigDecimal> withdrawals) {
        if (items.isEmpty() || withdrawals.isEmpty()) {
            throw new IllegalArgumentException("Заказ должен содержать блюда и списания");
        }

        var order = new Order();
        order.items = new HashMap<>(items);
        order.withdrawals = new HashMap<>(withdrawals);
        return order;
    }
}
