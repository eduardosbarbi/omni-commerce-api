package com.eduardoScremimexample.omni_commerce_api.dto;

import com.eduardoScremimexample.omni_commerce_api.entity.Appointment;
import com.eduardoScremimexample.omni_commerce_api.entity.AppointmentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record AppointmentResponse(
        UUID id,
        UUID clientId,
        UUID professionalId,
        UUID serviceItemId,
        LocalDateTime scheduledAt,
        BigDecimal priceAtBooking,
        AppointmentStatus status,
        LocalDateTime createdAt
) {

    public static AppointmentResponse from(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getClientId(),
                appointment.getProfessionalId(),
                appointment.getServiceItemId(),
                appointment.getScheduledAt(),
                appointment.getPriceAtBooking(),
                appointment.getStatus(),
                appointment.getCreatedAt()
        );
    }
}
