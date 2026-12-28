package com.eduardoScremimexample.omni_commerce_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateServiceItemRequest(
        @NotNull UUID professionalId,
        @NotBlank String title,
        String description,
        @NotNull @PositiveOrZero BigDecimal price,
        @NotNull @Positive Integer durationMinutes
) {
}
