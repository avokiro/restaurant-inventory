package io.github.avokiro.restaurantinventory.dish.controller;

import io.github.avokiro.restaurantinventory.dish.service.DishService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/dishes")
@RequiredArgsConstructor
public class DishController {
    private final DishService dishService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    int create(@Valid @RequestBody DishRequest request) {
        return dishService.create(request.name(), request.ingredients());
    }

    record DishRequest(
            @NotBlank @Size(max = 255) String name,
            @NotEmpty Map<@Positive Integer, @NotNull @Positive @Digits(integer = 9, fraction = 3) BigDecimal> ingredients
    ) {
    }
}
