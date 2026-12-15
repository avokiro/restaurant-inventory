package io.github.avokiro.restaurantinventory.dish.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Getter
@Entity
@Table(name = "dishes")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Dish {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @Column(nullable = false)
    String name;

    @ElementCollection
    @CollectionTable(name = "ingredients", joinColumns = @JoinColumn(name = "dish_id"))
    @MapKeyColumn(name = "product_id")
    @Column(name = "amount", nullable = false)
    Map<Integer, BigDecimal> ingredients;

    public static Dish create(String name, Map<Integer, BigDecimal> ingredients) {
        if (name.isBlank() || ingredients.isEmpty() || ingredients.values().stream().anyMatch(q -> q.signum() <= 0)) {
            throw new IllegalArgumentException("Укажите название блюда и количество каждого ингредиента");
        }

        var dish = new Dish();
        dish.name = name.strip();
        dish.ingredients = new HashMap<>(ingredients);
        return dish;
    }

    public Map<Integer, BigDecimal> getIngredients() {
        return Collections.unmodifiableMap(ingredients);
    }

    public void addRequirements(int portions, Map<Integer, BigDecimal> quantities) {
        ingredients.forEach((id, amount) ->
                quantities.merge(id, amount.multiply(BigDecimal.valueOf(portions)), BigDecimal::add));
    }
}
