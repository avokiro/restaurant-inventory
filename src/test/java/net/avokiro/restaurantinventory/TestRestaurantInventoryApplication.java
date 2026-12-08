package net.avokiro.restaurantinventory;

import io.github.avokiro.restaurantinventory.RestaurantInventoryApplication;
import org.springframework.boot.SpringApplication;

public class TestRestaurantInventoryApplication {

    public static void main(String[] args) {
        SpringApplication.from(RestaurantInventoryApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
