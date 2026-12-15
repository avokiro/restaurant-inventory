package io.github.avokiro.restaurantinventory.delivery.entity;

import io.github.avokiro.restaurantinventory.product.entity.Product;
import io.github.avokiro.restaurantinventory.product.model.UnitOfMeasure;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DeliveryItemTest {
    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void constructor_whenReceivedQuantityIsNotPositive_throwsIllegalArgumentException(int receivedQuantity) {
        var decimal = new BigDecimal(receivedQuantity);
        var product = newProduct();

        assertThatThrownBy(() -> new DeliveryItem(decimal, Instant.now(), product))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void constructor_whenReceivedQuantityIsPositive_initializesRemainingQuantity() {
        var receivedQuantity = new BigDecimal("2.5");
        var deliveryItem = new DeliveryItem(receivedQuantity, Instant.now(), newProduct());

        assertThat(deliveryItem.getReceivedQuantity()).isEqualTo(receivedQuantity);
        assertThat(deliveryItem.getRemainingQuantity()).isEqualTo(receivedQuantity);
    }

    @Test
    void create_whenPieceQuantityIsFractional_throwsIllegalArgumentException() {
        var product = Product.create("Яйца", UnitOfMeasure.PIECE);
        assertThatThrownBy(() -> DeliveryItem.create(new BigDecimal("1.5"), Instant.now(), product))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static Product newProduct() {
        return Product.create("name", UnitOfMeasure.KILOGRAM);
    }
}
