package io.github.avokiro.restaurantinventory.delivery.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record DeliveryRegisterRequest(
        @NotNull @Positive Integer number,
        @NotEmpty List<@NotNull @Valid DeliveryItemDto> items
) {
}
