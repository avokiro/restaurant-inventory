package io.github.avokiro.restaurantinventory.dish.repository;

import io.github.avokiro.restaurantinventory.dish.entity.Dish;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Set;

public interface DishRepository extends JpaRepository<Dish, Integer> {
    @EntityGraph(attributePaths = "ingredients")
    List<Dish> findAllByOrderByName();

    @EntityGraph(attributePaths = "ingredients")
    List<Dish> findByIdIn(Set<Integer> ids);
}
