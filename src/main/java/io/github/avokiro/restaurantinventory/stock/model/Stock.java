package io.github.avokiro.restaurantinventory.stock.model;

import io.github.avokiro.restaurantinventory.delivery.entity.DeliveryItem;
import io.github.avokiro.restaurantinventory.order.exception.InsufficientStockException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

public class Stock {
    private final Map<Integer, List<DeliveryItem>> batches = new HashMap<>();
    private final Map<Integer, BigDecimal> totals = new HashMap<>();

    public Stock(List<DeliveryItem> items, Instant now) {
        for (var item : items) {
            if (item.getExpiresAt().isAfter(now) && item.getRemainingQuantity().signum() > 0) {
                var id = item.getProduct().getId();
                batches.computeIfAbsent(id, key -> new ArrayList<>()).add(item);
                totals.merge(id, item.getRemainingQuantity(), BigDecimal::add);
            }
        }

        batches.values().forEach(list -> list.sort(Comparator.comparing(DeliveryItem::getExpiresAt)));
    }

    public BigDecimal available(int productId) {
        return totals.getOrDefault(productId, BigDecimal.ZERO);
    }

    public Optional<DeliveryItem> earliest(int productId) {
        return batches.getOrDefault(productId, List.of()).stream()
                .filter(item -> item.getRemainingQuantity().signum() > 0)
                .findFirst();
    }

    public Map<Integer, BigDecimal> shortage(Map<Integer, BigDecimal> required) {
        var missing = new HashMap<Integer, BigDecimal>();

        required.forEach((id, amount) -> {
            var deficit = amount.subtract(available(id));
            if (deficit.signum() > 0) {
                missing.put(id, deficit);
            }
        });

        return missing;
    }

    public Map<UUID, BigDecimal> withdraw(Map<Integer, BigDecimal> required) {
        var missing = shortage(required);
        if (!missing.isEmpty()) {
            throw new InsufficientStockException(missing);
        }

        var withdrawals = new HashMap<UUID, BigDecimal>();

        required.forEach((id, amount) -> {
            var remaining = amount;
            for (var item : batches.get(id)) {
                if (remaining.signum() == 0) {
                    break;
                }

                var taken = item.withdraw(remaining);
                if (taken.signum() > 0) {
                    withdrawals.put(item.getId(), taken);
                    remaining = remaining.subtract(taken);
                }
            }
            totals.put(id, available(id).subtract(amount));
        });

        return withdrawals;
    }
}
