package com.eduardoScremimexample.omni_commerce_api.dto;

import com.eduardoScremimexample.omni_commerce_api.entity.ServiceItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ServiceItemResponse(
        UUID id,
        UUID professionalId,
        String title,
        String description,
        BigDecimal price,
        Integer durationMinutes,
        boolean active,
        LocalDateTime createdAt
) {

    public static ServiceItemResponse from(ServiceItem serviceItem) {
        return new ServiceItemResponse(
                serviceItem.getId(),
                serviceItem.getProfessionalId(),
                serviceItem.getTitle(),
                serviceItem.getDescription(),
                serviceItem.getPrice(),
                serviceItem.getDurationMinutes(),
                serviceItem.isActive(),
                serviceItem.getCreatedAt()
        );
    }
}
