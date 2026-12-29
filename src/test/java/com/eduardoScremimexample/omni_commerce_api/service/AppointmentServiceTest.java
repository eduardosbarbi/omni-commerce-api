package com.eduardoScremimexample.omni_commerce_api.service;

import com.eduardoScremimexample.omni_commerce_api.document.AuditLog;
import com.eduardoScremimexample.omni_commerce_api.dto.CreateAppointmentRequest;
import com.eduardoScremimexample.omni_commerce_api.entity.Appointment;
import com.eduardoScremimexample.omni_commerce_api.entity.AppointmentStatus;
import com.eduardoScremimexample.omni_commerce_api.entity.ServiceItem;
import com.eduardoScremimexample.omni_commerce_api.exception.BusinessRuleException;
import com.eduardoScremimexample.omni_commerce_api.repository.AuditLogRepository;
import com.eduardoScremimexample.omni_commerce_api.repository.AppointmentRepository;
import com.eduardoScremimexample.omni_commerce_api.repository.ServiceItemRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AppointmentServiceTest {

    private final AppointmentRepository appointmentRepository = mock(AppointmentRepository.class);
    private final ServiceItemRepository serviceItemRepository = mock(ServiceItemRepository.class);
    private final AuditLogRepository auditLogRepository = mock(AuditLogRepository.class);
    private final AppointmentService appointmentService = new AppointmentService(
            appointmentRepository,
            serviceItemRepository,
            auditLogRepository
    );

    private UUID professionalId;
    private UUID serviceItemId;
    private UUID clientId;
    private LocalDateTime scheduledAt;
    private ServiceItem serviceItem;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        professionalId = UUID.randomUUID();
        serviceItemId = UUID.randomUUID();
        clientId = UUID.randomUUID();
        scheduledAt = LocalDateTime.now().plusDays(1);
        serviceItem = new ServiceItem(professionalId, "Consultation", null, new BigDecimal("75.00"), 30);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createUsesServiceItemPriceAndRecordsAuditEvent() throws Exception {
        setField(serviceItem, "id", serviceItemId);
        when(serviceItemRepository.findById(serviceItemId)).thenReturn(Optional.of(serviceItem));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> {
            Appointment appointment = invocation.getArgument(0);
            setField(appointment, "id", UUID.randomUUID());
            return appointment;
        });

        Appointment created = appointmentService.create(new CreateAppointmentRequest(
                clientId, professionalId, serviceItemId, scheduledAt
        ));

        assertEquals(new BigDecimal("75.00"), created.getPriceAtBooking());
        assertEquals(AppointmentStatus.PENDING, created.getStatus());
        var auditCaptor = org.mockito.ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(auditCaptor.capture());
        assertEquals("APPOINTMENT_CREATED", auditCaptor.getValue().getEventType());
        assertEquals(created.getId().toString(), auditCaptor.getValue().getEntityId());
        assertEquals(Map.of(
                "status", "PENDING",
                "scheduledAt", scheduledAt.toString()
        ), auditCaptor.getValue().getDetails());
    }

    @Test
    void createRejectsInactiveServiceItem() throws Exception {
        setField(serviceItem, "active", false);
        when(serviceItemRepository.findById(serviceItemId)).thenReturn(Optional.of(serviceItem));

        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () ->
                appointmentService.create(request()));

        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, exception.getStatus());
        verify(appointmentRepository, never()).save(any());
        verify(auditLogRepository, never()).save(any());
    }

    @Test
    void createRejectsServiceItemOwnedByAnotherProfessional() {
        ServiceItem otherProfessionalItem = new ServiceItem(
                UUID.randomUUID(), "Consultation", null, new BigDecimal("75.00"), 30
        );
        when(serviceItemRepository.findById(serviceItemId)).thenReturn(Optional.of(otherProfessionalItem));

        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () ->
                appointmentService.create(request()));

        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, exception.getStatus());
        verify(appointmentRepository, never()).save(any());
        verify(auditLogRepository, never()).save(any());
    }

    @Test
    void createRejectsConflictingAppointmentAndIgnoresCancelledAppointments() {
        when(serviceItemRepository.findById(serviceItemId)).thenReturn(Optional.of(serviceItem));
        when(appointmentRepository.existsByProfessionalIdAndScheduledAtAndStatusNot(
                professionalId, scheduledAt, AppointmentStatus.CANCELLED
        )).thenReturn(true);

        BusinessRuleException exception = assertThrows(BusinessRuleException.class, () ->
                appointmentService.create(request()));

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        verify(appointmentRepository).existsByProfessionalIdAndScheduledAtAndStatusNot(
                professionalId, scheduledAt, AppointmentStatus.CANCELLED
        );
        verify(appointmentRepository, never()).save(any());
        verify(auditLogRepository, never()).save(any());
    }

    @Test
    void confirmChangesPendingAppointmentAndRecordsAuditEvent() throws Exception {
        Appointment appointment = appointmentWithStatus(AppointmentStatus.PENDING);
        when(appointmentRepository.findById(any())).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(appointment)).thenReturn(appointment);

        Appointment confirmed = appointmentService.confirm((UUID) getField(appointment, "id"));

        assertEquals(AppointmentStatus.CONFIRMED, confirmed.getStatus());
        verifyAuditEvent("APPOINTMENT_CONFIRMED");
    }

    @Test
    void cancelChangesPendingAppointmentAndRecordsAuditEvent() throws Exception {
        Appointment appointment = appointmentWithStatus(AppointmentStatus.PENDING);
        when(appointmentRepository.findById(any())).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(appointment)).thenReturn(appointment);

        Appointment cancelled = appointmentService.cancel((UUID) getField(appointment, "id"));

        assertEquals(AppointmentStatus.CANCELLED, cancelled.getStatus());
        verifyAuditEvent("APPOINTMENT_CANCELLED");
    }

    @Test
    void completeChangesConfirmedAppointmentAndRecordsAuditEvent() throws Exception {
        Appointment appointment = appointmentWithStatus(AppointmentStatus.CONFIRMED);
        when(appointmentRepository.findById(any())).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(appointment)).thenReturn(appointment);

        Appointment completed = appointmentService.complete((UUID) getField(appointment, "id"));

        assertEquals(AppointmentStatus.COMPLETED, completed.getStatus());
        verifyAuditEvent("APPOINTMENT_COMPLETED");
    }

    @Test
    void rejectsInvalidStatusTransitionsWithoutSavingOrAuditing() throws Exception {
        Appointment confirmed = appointmentWithStatus(AppointmentStatus.CONFIRMED);
        assertInvalidTransition(confirmed, appointmentService::confirm);

        Appointment completed = appointmentWithStatus(AppointmentStatus.COMPLETED);
        assertInvalidTransition(completed, appointmentService::cancel);

        Appointment pending = appointmentWithStatus(AppointmentStatus.PENDING);
        assertInvalidTransition(pending, appointmentService::complete);

        verify(appointmentRepository, never()).save(any());
        verify(auditLogRepository, never()).save(any());
    }

    private CreateAppointmentRequest request() {
        return new CreateAppointmentRequest(clientId, professionalId, serviceItemId, scheduledAt);
    }

    private Appointment appointmentWithStatus(AppointmentStatus status) throws Exception {
        Appointment appointment = new Appointment(
                clientId, professionalId, serviceItemId, scheduledAt, new BigDecimal("75.00")
        );
        setField(appointment, "id", UUID.randomUUID());
        if (status == AppointmentStatus.CONFIRMED || status == AppointmentStatus.COMPLETED) {
            appointment.confirm();
        }
        if (status == AppointmentStatus.COMPLETED) {
            appointment.complete();
        }
        return appointment;
    }

    private void assertInvalidTransition(
            Appointment appointment,
            java.util.function.Function<UUID, Appointment> transition
    ) throws Exception {
        UUID id = (UUID) getField(appointment, "id");
        when(appointmentRepository.findById(id)).thenReturn(Optional.of(appointment));
        assertThrows(BusinessRuleException.class, () -> transition.apply(id));
    }

    private void verifyAuditEvent(String eventType) {
        var auditCaptor = org.mockito.ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(auditCaptor.capture());
        assertEquals(eventType, auditCaptor.getValue().getEventType());
    }

    private static Object getField(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
