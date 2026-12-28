package com.eduardoScremimexample.omni_commerce_api.service;

import com.eduardoScremimexample.omni_commerce_api.dto.CreateServiceItemRequest;
import com.eduardoScremimexample.omni_commerce_api.dto.ServiceItemResponse;
import com.eduardoScremimexample.omni_commerce_api.entity.ServiceItem;
import com.eduardoScremimexample.omni_commerce_api.exception.ResourceNotFoundException;
import com.eduardoScremimexample.omni_commerce_api.repository.ServiceItemRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ServiceItemService {

    private final ServiceItemRepository serviceItemRepository;

    public ServiceItemService(ServiceItemRepository serviceItemRepository) {
        this.serviceItemRepository = serviceItemRepository;
    }

    @CacheEvict(
            cacheNames = "activeServicesByProfessional",
            key = "#root.args[0].professionalId().toString()",
            cacheManager = "cacheManager"
    )
    public ServiceItem create(CreateServiceItemRequest request) {
        ServiceItem serviceItem = new ServiceItem(
                request.professionalId(),
                request.title(),
                request.description(),
                request.price(),
                request.durationMinutes()
        );
        return serviceItemRepository.save(serviceItem);
    }

    @Cacheable(
            cacheNames = "activeServicesByProfessional",
            key = "#root.args[0].toString()",
            cacheManager = "cacheManager"
    )
    public List<ServiceItemResponse> findActiveByProfessional(UUID professionalId) {
        return serviceItemRepository.findByProfessionalIdAndActiveTrue(professionalId).stream()
                .map(ServiceItemResponse::from)
                .toList();
    }

    public ServiceItem findById(UUID id) {
        return serviceItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service item not found: " + id));
    }
}
