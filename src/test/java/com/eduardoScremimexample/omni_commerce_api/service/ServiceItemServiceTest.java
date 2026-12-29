package com.eduardoScremimexample.omni_commerce_api.service;

import com.eduardoScremimexample.omni_commerce_api.dto.CreateServiceItemRequest;
import com.eduardoScremimexample.omni_commerce_api.dto.ServiceItemResponse;
import com.eduardoScremimexample.omni_commerce_api.entity.ServiceItem;
import com.eduardoScremimexample.omni_commerce_api.exception.ResourceNotFoundException;
import com.eduardoScremimexample.omni_commerce_api.repository.ServiceItemRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ServiceItemServiceTest {

    private final ServiceItemRepository serviceItemRepository = mock(ServiceItemRepository.class);
    private final ServiceItemService serviceItemService = new ServiceItemService(serviceItemRepository);

    @Test
    void createPersistsServiceItemFromRequest() {
        UUID professionalId = UUID.randomUUID();
        CreateServiceItemRequest request = new CreateServiceItemRequest(
                professionalId, "Consultation", "Initial session", new BigDecimal("80.00"), 45
        );
        when(serviceItemRepository.save(org.mockito.ArgumentMatchers.any(ServiceItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ServiceItem created = serviceItemService.create(request);

        assertEquals(professionalId, created.getProfessionalId());
        assertEquals("Consultation", created.getTitle());
        assertEquals("Initial session", created.getDescription());
        assertEquals(new BigDecimal("80.00"), created.getPrice());
        assertEquals(45, created.getDurationMinutes());
        assertEquals(true, created.isActive());
        verify(serviceItemRepository).save(org.mockito.ArgumentMatchers.any(ServiceItem.class));
    }

    @Test
    void findsActiveServicesByProfessionalAndMapsResponses() throws Exception {
        UUID professionalId = UUID.randomUUID();
        ServiceItem item = new ServiceItem(
                professionalId, "Consultation", null, new BigDecimal("80.00"), 45
        );
        UUID itemId = UUID.randomUUID();
        setField(item, "id", itemId);
        when(serviceItemRepository.findByProfessionalIdAndActiveTrue(professionalId))
                .thenReturn(List.of(item));

        List<ServiceItemResponse> results = serviceItemService.findActiveByProfessional(professionalId);

        assertEquals(1, results.size());
        assertEquals(itemId, results.get(0).id());
        assertEquals(professionalId, results.get(0).professionalId());
        assertEquals("Consultation", results.get(0).title());
        assertEquals(new BigDecimal("80.00"), results.get(0).price());
        assertEquals(true, results.get(0).active());
        verify(serviceItemRepository).findByProfessionalIdAndActiveTrue(professionalId);
    }

    @Test
    void findByIdThrowsWhenServiceItemDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(serviceItemRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> serviceItemService.findById(id));
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
