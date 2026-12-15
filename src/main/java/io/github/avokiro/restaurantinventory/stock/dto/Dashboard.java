package io.github.avokiro.restaurantinventory.stock.dto;

import io.github.avokiro.restaurantinventory.product.dto.ProductDto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record Dashboard(
        Instant asOf,
        List<Balance> products,
        List<Batch> batches,
        List<MenuItem> dishes,
        List<Offer> offers
) {
    public record Balance(ProductDto product, BigDecimal available, BigDecimal target, BigDecimal purchase) {
    }

    public record Batch(
            UUID id, int deliveryNumber, Instant receivedAt, int productId,
            BigDecimal received, BigDecimal remaining, Instant expiresAt, long secondsLeft, Status status
    ) {
    }

    public enum Status {
        FRESH, EXPIRING, EXPIRED
    }

    public record MenuItem(
            int id, String name, Map<Integer, BigDecimal> ingredients, Map<Integer, BigDecimal> missing
    ) {
    }

    public record Offer(
            int dishId, String dishName, int productId, String productName, Instant expiresAt, BigDecimal shareUsed
    ) {
    }
}
