package com.eduardoScremimexample.omni_commerce_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "service_items")
public class ServiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "professional_id", nullable = false)
    private UUID professionalId;

    @Column(nullable = false)
    private String title;

    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected ServiceItem() {
    }

    public ServiceItem(
            UUID professionalId,
            String title,
            String description,
            BigDecimal price,
            Integer durationMinutes
    ) {
        this.professionalId = Objects.requireNonNull(professionalId, "professionalId must not be null");
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.price = Objects.requireNonNull(price, "price must not be null");
        if (this.price.signum() < 0) {
            throw new IllegalArgumentException("price must not be negative");
        }
        this.durationMinutes = Objects.requireNonNull(durationMinutes, "durationMinutes must not be null");
        if (this.durationMinutes <= 0) {
            throw new IllegalArgumentException("durationMinutes must be greater than zero");
        }
        this.description = description;
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getProfessionalId() {
        return professionalId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ServiceItem serviceItem)) {
            return false;
        }
        return Objects.equals(id, serviceItem.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
