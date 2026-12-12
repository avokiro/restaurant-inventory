package io.github.avokiro.restaurantinventory;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class RestaurantInventoryApplicationTests {

    @Test
    void contextLoads() {
    }

}
