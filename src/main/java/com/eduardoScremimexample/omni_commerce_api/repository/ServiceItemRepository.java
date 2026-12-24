package com.eduardoScremimexample.omni_commerce_api.repository;

import com.eduardoScremimexample.omni_commerce_api.entity.ServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, UUID> {

    List<ServiceItem> findByProfessionalIdAndActiveTrue(UUID professionalId);
}
