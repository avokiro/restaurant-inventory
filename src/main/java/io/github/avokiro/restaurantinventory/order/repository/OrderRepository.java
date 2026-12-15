package io.github.avokiro.restaurantinventory.order.repository;

import io.github.avokiro.restaurantinventory.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
}
