package io.github.avokiro.restaurantinventory.order.exception;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Map;

@Getter
public class InsufficientStockException extends RuntimeException {
    private final Map<Integer, BigDecimal> missing;

    public InsufficientStockException(Map<Integer, BigDecimal> missing) {
        super("Недостаточно продуктов");
        this.missing = Map.copyOf(missing);
    }
}
