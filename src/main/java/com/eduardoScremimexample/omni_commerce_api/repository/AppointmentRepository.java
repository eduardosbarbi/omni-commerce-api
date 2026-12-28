package com.eduardoScremimexample.omni_commerce_api.repository;

import com.eduardoScremimexample.omni_commerce_api.entity.Appointment;
import com.eduardoScremimexample.omni_commerce_api.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findByClientId(UUID clientId);

    List<Appointment> findByProfessionalId(UUID professionalId);

    boolean existsByProfessionalIdAndScheduledAtAndStatusNot(
            UUID professionalId,
            LocalDateTime scheduledAt,
            AppointmentStatus status
    );
}
