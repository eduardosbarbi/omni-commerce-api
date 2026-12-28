package com.eduardoScremimexample.omni_commerce_api.service;

import com.eduardoScremimexample.omni_commerce_api.dto.CreateAppointmentRequest;
import com.eduardoScremimexample.omni_commerce_api.document.AuditLog;
import com.eduardoScremimexample.omni_commerce_api.entity.Appointment;
import com.eduardoScremimexample.omni_commerce_api.entity.AppointmentStatus;
import com.eduardoScremimexample.omni_commerce_api.entity.ServiceItem;
import com.eduardoScremimexample.omni_commerce_api.exception.BusinessRuleException;
import com.eduardoScremimexample.omni_commerce_api.exception.ResourceNotFoundException;
import com.eduardoScremimexample.omni_commerce_api.repository.AuditLogRepository;
import com.eduardoScremimexample.omni_commerce_api.repository.AppointmentRepository;
import com.eduardoScremimexample.omni_commerce_api.repository.ServiceItemRepository;
import com.eduardoScremimexample.omni_commerce_api.security.AuthenticatedPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final AuditLogRepository auditLogRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            ServiceItemRepository serviceItemRepository,
            AuditLogRepository auditLogRepository
    ) {
        this.appointmentRepository = appointmentRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.auditLogRepository = auditLogRepository;
    }

    public Appointment create(CreateAppointmentRequest request) {
        ServiceItem serviceItem = serviceItemRepository.findById(request.serviceItemId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Service item not found: " + request.serviceItemId()
                ));

        if (!serviceItem.isActive()) {
            throw new BusinessRuleException("Service item is inactive", HttpStatus.UNPROCESSABLE_CONTENT);
        }
        if (!serviceItem.getProfessionalId().equals(request.professionalId())) {
            throw new BusinessRuleException(
                    "Service item does not belong to the specified professional",
                    HttpStatus.UNPROCESSABLE_CONTENT
            );
        }
        if (appointmentRepository.existsByProfessionalIdAndScheduledAtAndStatusNot(
                request.professionalId(),
                request.scheduledAt(),
                AppointmentStatus.CANCELLED
        )) {
            throw new BusinessRuleException("Professional already has an appointment at this time", HttpStatus.CONFLICT);
        }

        Appointment appointment = new Appointment(
                request.clientId(),
                request.professionalId(),
                request.serviceItemId(),
                request.scheduledAt(),
                serviceItem.getPrice()
        );
        Appointment savedAppointment = appointmentRepository.save(appointment);
        recordAuditEvent(savedAppointment, "APPOINTMENT_CREATED");
        return savedAppointment;
    }

    @Transactional
    public Appointment confirm(UUID id) {
        return transition(id, Appointment::confirm);
    }

    @Transactional
    public Appointment cancel(UUID id) {
        return transition(id, Appointment::cancel);
    }

    @Transactional
    public Appointment complete(UUID id) {
        return transition(id, Appointment::complete);
    }

    public List<Appointment> findByClient(UUID clientId) {
        return appointmentRepository.findByClientId(clientId);
    }

    public List<Appointment> findByProfessional(UUID professionalId) {
        return appointmentRepository.findByProfessionalId(professionalId);
    }

    private Appointment transition(UUID id, Consumer<Appointment> action) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
        try {
            action.accept(appointment);
        } catch (IllegalStateException exception) {
            throw new BusinessRuleException(exception.getMessage(), HttpStatus.CONFLICT);
        }
        Appointment savedAppointment = appointmentRepository.save(appointment);
        recordAuditEvent(savedAppointment, "APPOINTMENT_" + savedAppointment.getStatus().name());
        return savedAppointment;
    }

    private void recordAuditEvent(Appointment appointment, String eventType) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String actorId = authentication != null
                && authentication.getPrincipal() instanceof AuthenticatedPrincipal principal
                ? principal.userId().toString()
                : "system";
        auditLogRepository.save(new AuditLog(
                eventType,
                appointment.getId().toString(),
                actorId,
                Map.of(
                        "status", appointment.getStatus().name(),
                        "scheduledAt", appointment.getScheduledAt().toString()
                )
        ));
    }
}
