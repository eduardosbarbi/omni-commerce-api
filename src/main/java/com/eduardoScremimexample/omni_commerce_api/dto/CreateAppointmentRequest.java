package com.eduardoScremimexample.omni_commerce_api.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateAppointmentRequest(
        @NotNull UUID clientId,
        @NotNull UUID professionalId,
        @NotNull UUID serviceItemId,
        @NotNull @Future LocalDateTime scheduledAt
) {
}
