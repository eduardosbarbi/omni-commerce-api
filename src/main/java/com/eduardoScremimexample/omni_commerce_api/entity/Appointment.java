package com.eduardoScremimexample.omni_commerce_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "client_id", nullable = false)
    private UUID clientId;

    @Column(name = "professional_id", nullable = false)
    private UUID professionalId;

    @Column(name = "service_item_id", nullable = false)
    private UUID serviceItemId;

    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime scheduledAt;

    @Column(name = "price_at_booking", nullable = false)
    private BigDecimal priceAtBooking;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Appointment() {
    }

    public Appointment(
            UUID clientId,
            UUID professionalId,
            UUID serviceItemId,
            LocalDateTime scheduledAt,
            BigDecimal priceAtBooking
    ) {
        this.clientId = Objects.requireNonNull(clientId, "clientId must not be null");
        this.professionalId = Objects.requireNonNull(professionalId, "professionalId must not be null");
        this.serviceItemId = Objects.requireNonNull(serviceItemId, "serviceItemId must not be null");
        this.scheduledAt = Objects.requireNonNull(scheduledAt, "scheduledAt must not be null");
        this.priceAtBooking = Objects.requireNonNull(priceAtBooking, "priceAtBooking must not be null");
        if (this.priceAtBooking.signum() < 0) {
            throw new IllegalArgumentException("priceAtBooking must not be negative");
        }
        this.status = AppointmentStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getClientId() {
        return clientId;
    }

    public UUID getProfessionalId() {
        return professionalId;
    }

    public UUID getServiceItemId() {
        return serviceItemId;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public BigDecimal getPriceAtBooking() {
        return priceAtBooking;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void confirm() {
        requireStatus(AppointmentStatus.PENDING, "confirm");
        this.status = AppointmentStatus.CONFIRMED;
    }

    public void cancel() {
        if (status != AppointmentStatus.PENDING && status != AppointmentStatus.CONFIRMED) {
            throw new IllegalStateException("Only pending or confirmed appointments can be cancelled");
        }
        this.status = AppointmentStatus.CANCELLED;
    }

    public void complete() {
        requireStatus(AppointmentStatus.CONFIRMED, "complete");
        this.status = AppointmentStatus.COMPLETED;
    }

    private void requireStatus(AppointmentStatus expected, String action) {
        if (status != expected) {
            throw new IllegalStateException("Cannot " + action + " appointment with status " + status);
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Appointment appointment)) {
            return false;
        }
        return Objects.equals(id, appointment.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
