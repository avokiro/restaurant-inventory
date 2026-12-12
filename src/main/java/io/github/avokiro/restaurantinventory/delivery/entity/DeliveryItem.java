package io.github.avokiro.restaurantinventory.delivery.entity;

import io.github.avokiro.restaurantinventory.product.entity.Product;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(name = "delivery_items", check = {
        @CheckConstraint(
                name = "ck_delivery_items_received_quantity",
                constraint = "received_quantity > 0 AND received_quantity < 'Infinity'::numeric"
        ),
        @CheckConstraint(
                name = "ck_delivery_items_remaining_quantity",
                constraint = "remaining_quantity BETWEEN 0 AND received_quantity"
        )
})
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeliveryItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Column(nullable = false)
    BigDecimal receivedQuantity;

    @Column(nullable = false)
    BigDecimal remainingQuantity;

    @Column(nullable = false)
    Instant expiresAt;

    @Setter(AccessLevel.PROTECTED)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_id", nullable = false)
    Delivery delivery;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    Product product;

    protected DeliveryItem(@NonNull BigDecimal receivedQuantity, @NonNull Instant expiresAt, @NonNull Product product) {
        if (receivedQuantity.signum() <= 0) {
            throw new IllegalArgumentException("Count cannot be less or equal zero");
        }

        this.receivedQuantity = receivedQuantity;
        this.remainingQuantity = receivedQuantity;
        this.expiresAt = expiresAt;
        this.product = product;
    }

    public static DeliveryItem create(@NonNull BigDecimal amount, @NonNull Instant expiresAt, @NonNull Product product) {
        return new DeliveryItem(amount, expiresAt, product);
    }
}
