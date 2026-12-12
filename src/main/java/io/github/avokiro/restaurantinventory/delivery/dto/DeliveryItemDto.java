package io.github.avokiro.restaurantinventory.delivery.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;

public record DeliveryItemDto(
        @NotNull @Positive Integer productId,
        @NotNull @Positive BigDecimal amount,
        @NotNull Instant expiresAt
) {
}
