package io.github.avokiro.restaurantinventory.delivery.entity;

import io.github.avokiro.restaurantinventory.product.entity.Product;
import io.github.avokiro.restaurantinventory.product.model.UnitOfMeasure;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DeliveryTest {
    @Test
    void constructor_whenItemsAreValid_setsDeliveryOnEachItem() {
        var product = Product.create("name", UnitOfMeasure.KILOGRAM);
        var item = new DeliveryItem(BigDecimal.ONE, Instant.now(), product);
        var delivery = new Delivery(1, Set.of(item));

        assertThat(item.getDelivery()).isSameAs(delivery);
    }

    @Test
    void constructor_whenItemsAreEmpty_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> new Delivery(1, Collections.emptySet()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void constructor_whenNumberIsNotPositive_throwsIllegalArgumentException(int number) {
        var product = Product.create("name", UnitOfMeasure.KILOGRAM);
        var item = new DeliveryItem(BigDecimal.ONE, Instant.now(), product);

        assertThatThrownBy(() -> new Delivery(number, Set.of(item)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
