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
@Table(name = "delivery_items")
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeliveryItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Column(nullable = false, updatable = false)
    BigDecimal receivedQuantity;

    @Column(nullable = false)
    BigDecimal remainingQuantity;

    @Column(nullable = false, updatable = false)
    Instant expiresAt;

    @Setter(AccessLevel.PROTECTED)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_id", nullable = false, updatable = false)
    Delivery delivery;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, updatable = false)
    Product product;

    protected DeliveryItem(@NonNull BigDecimal receivedQuantity, @NonNull Instant expiresAt, @NonNull Product product) {
        if (receivedQuantity.signum() <= 0) {
            throw new IllegalArgumentException("Count cannot be less or equal zero");
        }

        product.getUnitOfMeasure().validate(receivedQuantity);
        this.receivedQuantity = receivedQuantity;
        this.remainingQuantity = receivedQuantity;
        this.expiresAt = expiresAt;
        this.product = product;
    }

    public BigDecimal withdraw(@NonNull BigDecimal requested) {
        if (requested.signum() <= 0) {
            throw new IllegalArgumentException("Requested quantity must be positive");
        }

        var amount = remainingQuantity.min(requested);
        remainingQuantity = remainingQuantity.subtract(amount);
        return amount;
    }

    public static DeliveryItem create(@NonNull BigDecimal amount, @NonNull Instant expiresAt, @NonNull Product product) {
        return new DeliveryItem(amount, expiresAt, product);
    }
}
