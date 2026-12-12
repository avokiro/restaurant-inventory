package io.github.avokiro.restaurantinventory.delivery.entity;

import io.github.avokiro.restaurantinventory.delivery.dto.DeliveryItemDto;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Entity
@Table(
        name = "deliveries",
        indexes = @Index(name = "idx_delivery_number", columnList = "number", unique = true),
        check = @CheckConstraint(name = "ck_deliveries_positive_number", constraint = "number > 0")
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Delivery {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Column(nullable = false, updatable = false)
    int number;

    @CreationTimestamp
    @Column(nullable = false)
    Instant createdAt;

    @Getter(AccessLevel.NONE)
    @OneToMany(mappedBy = "delivery", cascade = CascadeType.ALL, orphanRemoval = true)
    Set<DeliveryItem> items;

    protected Delivery(int number, @NonNull Set<DeliveryItem> items) {
        if (number <= 0) {
            throw new IllegalArgumentException("Delivery number cannot be less or equal zero");
        }

        if (items.isEmpty()) {
            throw new IllegalArgumentException("Items cannot be empty");
        }

        this.number = number;
        this.items = new HashSet<>(items);
        this.items.forEach(item -> item.setDelivery(this));
    }

    public static Delivery create(int number, Set<DeliveryItem> items) {
        return new Delivery(number, items);
    }
}
