package io.github.avokiro.restaurantinventory.delivery.repository;

import io.github.avokiro.restaurantinventory.delivery.entity.DeliveryItem;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
public interface DeliveryItemRepository extends JpaRepository<DeliveryItem, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select item from DeliveryItem item
            where item.product.id in :productIds and item.remainingQuantity > 0
              and item.expiresAt > current_timestamp
            order by item.product.id, item.expiresAt, item.id
            """)
    List<DeliveryItem> lockAvailable(Set<Integer> productIds);

    @Query("""
            select item from DeliveryItem item join fetch item.delivery join fetch item.product
            where item.remainingQuantity > 0
            order by item.expiresAt, item.id
            """)
    List<DeliveryItem> findRemaining();

}
