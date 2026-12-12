package io.github.avokiro.restaurantinventory.product.repository;

import io.github.avokiro.restaurantinventory.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {
}
