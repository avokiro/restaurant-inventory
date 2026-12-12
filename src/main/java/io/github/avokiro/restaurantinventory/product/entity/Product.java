package io.github.avokiro.restaurantinventory.product.entity;

import io.github.avokiro.restaurantinventory.product.model.UnitOfMeasure;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.experimental.FieldDefaults;

@Getter
@Entity
@Table(
        name = "products",
        indexes = @Index(name = "idx_product_name", columnList = "name", unique = true),
        check = @CheckConstraint(name = "ck_products_name_not_blank", constraint = "name ~ '[^[:space:]]'")
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    UnitOfMeasure unitOfMeasure;

    @Column(nullable = false, unique = true)
    String name;

    protected Product(@NonNull String name, @NonNull UnitOfMeasure unitOfMeasure) {
        this.name = name;
        this.unitOfMeasure = unitOfMeasure;
    }

    public static Product create(@NonNull String name, @NonNull UnitOfMeasure unitOfMeasure) {
        return new Product(name, unitOfMeasure);
    }
}
