package io.github.avokiro.restaurantinventory.product.model;

import java.math.BigDecimal;

public enum UnitOfMeasure {
    KILOGRAM,
    LITER,
    PIECE;

    public void validate(BigDecimal quantity) {
        if (this == PIECE && quantity.stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException("Штучные продукты учитываются целыми единицами");
        }
    }
}
