package io.github.avokiro.restaurantinventory.order.controller;

import io.github.avokiro.restaurantinventory.order.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    UUID place(@Valid @RequestBody OrderRequest request) {
        return orderService.place(request.items());
    }

    record OrderRequest(@NotEmpty Map<@Positive Integer, @NotNull @Positive @Max(10000) Integer> items) {
    }
}
