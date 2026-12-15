package io.github.avokiro.restaurantinventory.product.entity;

import io.github.avokiro.restaurantinventory.product.model.UnitOfMeasure;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Getter
@Entity
@Table(name = "products")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    UnitOfMeasure unitOfMeasure;

    @Column(nullable = false)
    String name;

    @Column(nullable = false)
    BigDecimal targetQuantity = BigDecimal.ZERO;

    public void changeTarget(@NonNull BigDecimal quantity) {
        if (quantity.signum() < 0) {
            throw new IllegalArgumentException("Target quantity cannot be negative");
        }

        unitOfMeasure.validate(quantity);
        targetQuantity = quantity;
    }

    protected Product(@NonNull String name, @NonNull UnitOfMeasure unitOfMeasure) {
        if (name.isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank");
        }

        this.name = name.strip();
        this.unitOfMeasure = unitOfMeasure;
    }

    public static Product create(@NonNull String name, @NonNull UnitOfMeasure unitOfMeasure) {
        return new Product(name, unitOfMeasure);
    }
}
