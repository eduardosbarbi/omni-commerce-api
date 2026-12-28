package com.eduardoScremimexample.omni_commerce_api.controller;

import com.eduardoScremimexample.omni_commerce_api.dto.CreateServiceItemRequest;
import com.eduardoScremimexample.omni_commerce_api.dto.ServiceItemResponse;
import com.eduardoScremimexample.omni_commerce_api.service.ServiceItemService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/services")
public class ServiceItemController {

    private final ServiceItemService serviceItemService;

    public ServiceItemController(ServiceItemService serviceItemService) {
        this.serviceItemService = serviceItemService;
    }

    @PostMapping
    public ResponseEntity<ServiceItemResponse> create(@Valid @RequestBody CreateServiceItemRequest request) {
        ServiceItemResponse response = ServiceItemResponse.from(serviceItemService.create(request));
        return ResponseEntity.created(URI.create("/api/services/" + response.id())).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ServiceItemResponse>> findActiveByProfessional(
            @RequestParam UUID professionalId
    ) {
        List<ServiceItemResponse> services = serviceItemService.findActiveByProfessional(professionalId).stream()
                .map(ServiceItemResponse::from)
                .toList();
        return ResponseEntity.ok(services);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceItemResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ServiceItemResponse.from(serviceItemService.findById(id)));
    }
}
