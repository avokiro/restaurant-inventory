package io.github.avokiro.restaurantinventory.product.exception;

import lombok.Getter;

import java.util.Set;

@Getter
public class ProductNotFoundException extends RuntimeException {
    private final Set<Integer> missingProductIds;

    public ProductNotFoundException(Set<Integer> missingProductIds) {
        super("Продукты не найдены: " + missingProductIds);
        this.missingProductIds = Set.copyOf(missingProductIds);
    }
}
