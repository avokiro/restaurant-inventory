package io.github.avokiro.restaurantinventory.stock.service;

import io.github.avokiro.restaurantinventory.delivery.entity.DeliveryItem;
import io.github.avokiro.restaurantinventory.delivery.repository.DeliveryItemRepository;
import io.github.avokiro.restaurantinventory.dish.repository.DishRepository;
import io.github.avokiro.restaurantinventory.product.dto.ProductDto;
import io.github.avokiro.restaurantinventory.product.repository.ProductRepository;
import io.github.avokiro.restaurantinventory.stock.dto.Dashboard.*;
import io.github.avokiro.restaurantinventory.stock.dto.Dashboard;
import io.github.avokiro.restaurantinventory.stock.model.Stock;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class StockService {
    private static final Duration WARNING_PERIOD = Duration.ofHours(48);

    private final DeliveryItemRepository deliveryItemRepository;
    private final ProductRepository productRepository;
    private final DishRepository dishRepository;
    private final OfferService offerService;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Dashboard dashboard() {
        var items = deliveryItemRepository.findRemaining();
        var now = Instant.now();
        var deadline = now.plus(WARNING_PERIOD);
        var stock = new Stock(items, now);

        var balances = productRepository.findAll(Sort.by("name")).stream()
                .map(product -> {
                    var available = stock.available(product.getId());
                    var target = product.getTargetQuantity();
                    var purchase = target.subtract(available).max(BigDecimal.ZERO);

                    return new Balance(ProductDto.from(product), available, target, purchase);
                })
                .toList();

        var menu = dishRepository.findAllByOrderByName().stream()
                .map(dish -> new MenuItem(dish.getId(), dish.getName(), dish.getIngredients(),
                        stock.shortage(dish.getIngredients())))
                .toList();

        var batches = items.stream().map(item -> toBatch(item, now, deadline)).toList();
        return new Dashboard(now, balances, batches, menu, offerService.recommend(menu, stock, deadline));
    }

    private Batch toBatch(DeliveryItem item, Instant now, Instant deadline) {
        var expiry = item.getExpiresAt();
        var delivery = item.getDelivery();
        var status = expiry.isAfter(deadline) ? Status.FRESH : Status.EXPIRING;
        if (!expiry.isAfter(now)) {
            status = Status.EXPIRED;
        }

        return new Batch(item.getId(), delivery.getNumber(), delivery.getCreatedAt(), item.getProduct().getId(),
                item.getReceivedQuantity(), item.getRemainingQuantity(), expiry,
                Duration.between(now, expiry).getSeconds(), status);
    }
}
