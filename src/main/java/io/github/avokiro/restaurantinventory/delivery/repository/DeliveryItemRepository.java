package io.github.avokiro.restaurantinventory.delivery.repository;

import io.github.avokiro.restaurantinventory.delivery.entity.DeliveryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeliveryItemRepository extends JpaRepository<DeliveryItem, Integer> {

}
