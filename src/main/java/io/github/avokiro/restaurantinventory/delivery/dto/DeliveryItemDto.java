package io.github.avokiro.restaurantinventory.delivery.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public record DeliveryItemDto(
        @NotNull @Positive Integer productId,
        @NotNull @Positive @Digits(integer = 9, fraction = 3) BigDecimal amount,
        Instant expiresAt,
        @Positive @Max(87600) Integer shelfLifeHours
) {
    public DeliveryItemDto(Integer productId, BigDecimal amount, Instant expiresAt) {
        this(productId, amount, expiresAt, null);
    }

    @AssertTrue
    public boolean isExpirySpecified() {
        return (expiresAt == null) != (shelfLifeHours == null);
    }

    public Instant expiryFrom(Instant receivedAt) {
        if (!isExpirySpecified()) {
            throw new IllegalArgumentException("Укажите дату окончания срока годности или срок хранения в часах");
        }

        return expiresAt != null ? expiresAt : receivedAt.plus(shelfLifeHours, ChronoUnit.HOURS);
    }
}
