package io.github.avokiro.restaurantinventory;

import io.github.avokiro.restaurantinventory.delivery.dto.DeliveryItemDto;
import io.github.avokiro.restaurantinventory.delivery.service.DeliveryRegisterService;
import io.github.avokiro.restaurantinventory.dish.service.DishService;
import io.github.avokiro.restaurantinventory.order.exception.InsufficientStockException;
import io.github.avokiro.restaurantinventory.order.service.OrderService;
import io.github.avokiro.restaurantinventory.product.model.UnitOfMeasure;
import io.github.avokiro.restaurantinventory.product.service.ProductService;
import io.github.avokiro.restaurantinventory.stock.dto.Dashboard;
import io.github.avokiro.restaurantinventory.stock.service.StockService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class RestaurantInventoryApplicationTests {
    @Autowired
    ProductService products;
    @Autowired
    DeliveryRegisterService deliveries;
    @Autowired
    DishService dishes;
    @Autowired
    OrderService orders;
    @Autowired
    StockService stock;

    @Test
    void place_whenDishesShareIngredient_withdrawsEarliestValidBatchesFirst() {
        var product = products.create("Томаты", UnitOfMeasure.KILOGRAM, new BigDecimal("5")).id();
        var salad = dishes.create("Салат", Map.of(product, new BigDecimal("0.1")));
        var soup = dishes.create("Суп", Map.of(product, new BigDecimal("0.15")));
        var now = Instant.now();

        deliveries.register(1, List.of(
                new DeliveryItemDto(product, new BigDecimal("0.2"), now.plusSeconds(300000)),
                new DeliveryItemDto(product, BigDecimal.ONE, now.minusSeconds(30)),
                new DeliveryItemDto(product, new BigDecimal("0.1"), now.plusSeconds(3600))
        ));

        assertThat(stock.dashboard().offers()).hasSize(2);
        orders.place(Map.of(salad, 1, soup, 1));

        var dashboard = stock.dashboard();
        var balance = dashboard.products().getFirst();
        assertThat(balance.available()).isEqualByComparingTo("0.05");
        assertThat(balance.purchase()).isEqualByComparingTo("4.95");
        assertThat(dashboard.offers()).isEmpty();
        assertThat(dashboard.dishes()).allMatch(dish -> !dish.missing().isEmpty());
        assertThat(dashboard.batches()).hasSize(2);
        assertThat(dashboard.batches().getFirst().status()).isEqualTo(Dashboard.Status.EXPIRED);
        assertThat(dashboard.batches().getFirst().remaining()).isEqualByComparingTo("1");
        assertThat(dashboard.batches().getLast().remaining()).isEqualByComparingTo("0.05");
    }

    @Test
    void dashboard_whenExpiryIsEqual_prioritizesLargerShareOfBatch() {
        var product = products.create("Молоко", UnitOfMeasure.LITER, BigDecimal.ONE).id();
        var small = dishes.create("Кофе", Map.of(product, new BigDecimal("0.1")));
        var large = dishes.create("Коктейль", Map.of(product, new BigDecimal("0.3")));
        deliveries.register(3, List.of(new DeliveryItemDto(product, BigDecimal.ONE, null, 24)));

        var dashboard = stock.dashboard();
        assertThat(dashboard.batches().getFirst().secondsLeft()).isBetween(86340L, 86400L);
        assertThat(dashboard.offers()).extracting(Dashboard.Offer::dishId).containsExactly(large, small);
    }

    @Test
    void place_whenCombinedAmountExceedsStock_rejectsWholeOrder() {
        var product = products.create("Яйца", UnitOfMeasure.PIECE, BigDecimal.TEN).id();
        var omelette = dishes.create("Омлет", Map.of(product, BigDecimal.TWO));
        deliveries.register(2, List.of(new DeliveryItemDto(product, BigDecimal.TWO, Instant.now().plusSeconds(600))));

        assertThatThrownBy(() -> orders.place(Map.of(omelette, 2)))
                .isInstanceOf(InsufficientStockException.class);
        assertThat(stock.dashboard().products().getFirst().available()).isEqualByComparingTo("2");
    }
}
