package io.github.avokiro.restaurantinventory.product.dto;

import io.github.avokiro.restaurantinventory.product.entity.Product;
import io.github.avokiro.restaurantinventory.product.model.UnitOfMeasure;

public record ProductDto(
        Integer id,
        String name,
        UnitOfMeasure unitOfMeasure
) {
    public static ProductDto from(Product product) {
        return new ProductDto(product.getId(), product.getName(), product.getUnitOfMeasure());
    }
}
