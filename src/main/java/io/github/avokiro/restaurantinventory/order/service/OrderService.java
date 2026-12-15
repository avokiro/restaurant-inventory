package io.github.avokiro.restaurantinventory.order.service;

import io.github.avokiro.restaurantinventory.delivery.repository.DeliveryItemRepository;
import io.github.avokiro.restaurantinventory.dish.repository.DishRepository;
import io.github.avokiro.restaurantinventory.order.entity.Order;
import io.github.avokiro.restaurantinventory.order.repository.OrderRepository;
import io.github.avokiro.restaurantinventory.stock.model.Stock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final DishRepository dishRepository;
    private final DeliveryItemRepository deliveryItemRepository;

    @Transactional
    public UUID place(Map<Integer, Integer> items) {
        var dishes = dishRepository.findByIdIn(items.keySet());
        if (dishes.size() != items.size()) {
            throw new NoSuchElementException("Блюдо не найдено");
        }

        var required = new HashMap<Integer, BigDecimal>();
        dishes.forEach(dish -> dish.addRequirements(items.get(dish.getId()), required));

        var batches = deliveryItemRepository.lockAvailable(required.keySet());
        var stock = new Stock(batches, Instant.now());
        var order = Order.create(items, stock.withdraw(required));

        return orderRepository.save(order).getId();
    }
}
