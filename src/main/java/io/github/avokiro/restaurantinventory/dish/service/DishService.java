package io.github.avokiro.restaurantinventory.dish.service;

import io.github.avokiro.restaurantinventory.dish.entity.Dish;
import io.github.avokiro.restaurantinventory.dish.repository.DishRepository;
import io.github.avokiro.restaurantinventory.product.exception.ProductNotFoundException;
import io.github.avokiro.restaurantinventory.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DishService {
    private final DishRepository dishRepository;
    private final ProductRepository productRepository;

    @Transactional
    public int create(String name, Map<Integer, BigDecimal> ingredients) {
        var missing = new HashSet<>(ingredients.keySet());
        var products = productRepository.findAllById(ingredients.keySet());

        for (var product : products) {
            missing.remove(product.getId());
            product.getUnitOfMeasure().validate(ingredients.get(product.getId()));
        }

        if (!missing.isEmpty()) {
            throw new ProductNotFoundException(missing);
        }

        return dishRepository.save(Dish.create(name, ingredients)).getId();
    }
}
