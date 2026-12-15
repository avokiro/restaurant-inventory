package io.github.avokiro.restaurantinventory.stock.service;

import io.github.avokiro.restaurantinventory.stock.dto.Dashboard.MenuItem;
import io.github.avokiro.restaurantinventory.stock.dto.Dashboard.Offer;
import io.github.avokiro.restaurantinventory.stock.model.Stock;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class OfferService {
    private static final Comparator<Offer> PRIORITY = Comparator.comparing(Offer::expiresAt)
            .thenComparing(Offer::shareUsed, Comparator.reverseOrder())
            .thenComparing(Offer::dishId)
            .thenComparing(Offer::productId);

    public List<Offer> recommend(List<MenuItem> menu, Stock stock, Instant deadline) {
        return menu.stream()
                .filter(dish -> dish.missing().isEmpty())
                .map(dish -> bestOffer(dish, stock, deadline))
                .flatMap(Optional::stream)
                .sorted(PRIORITY)
                .toList();
    }

    private Optional<Offer> bestOffer(MenuItem dish, Stock stock, Instant deadline) {
        return dish.ingredients().keySet().stream()
                .map(id -> stock.earliest(id)
                        .filter(item -> !item.getExpiresAt().isAfter(deadline))
                        .map(item -> {
                            var quantity = item.getRemainingQuantity();
                            var share = dish.ingredients().get(id).min(quantity)
                                    .divide(quantity, 6, RoundingMode.HALF_UP);

                            return new Offer(dish.id(), dish.name(), id, item.getProduct().getName(),
                                    item.getExpiresAt(), share);
                        }))
                .flatMap(Optional::stream)
                .min(PRIORITY);
    }
}
