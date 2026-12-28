package com.eduardoScremimexample.omni_commerce_api.controller;

import com.eduardoScremimexample.omni_commerce_api.dto.AppointmentResponse;
import com.eduardoScremimexample.omni_commerce_api.dto.CreateAppointmentRequest;
import com.eduardoScremimexample.omni_commerce_api.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponse> create(@Valid @RequestBody CreateAppointmentRequest request) {
        AppointmentResponse response = AppointmentResponse.from(appointmentService.create(request));
        return ResponseEntity.created(URI.create("/api/appointments/" + response.id())).body(response);
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<AppointmentResponse>> findByClient(@PathVariable UUID clientId) {
        List<AppointmentResponse> appointments = appointmentService.findByClient(clientId).stream()
                .map(AppointmentResponse::from)
                .toList();
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/professional/{professionalId}")
    public ResponseEntity<List<AppointmentResponse>> findByProfessional(@PathVariable UUID professionalId) {
        List<AppointmentResponse> appointments = appointmentService.findByProfessional(professionalId).stream()
                .map(AppointmentResponse::from)
                .toList();
        return ResponseEntity.ok(appointments);
    }

    @PatchMapping("/{id}/confirm")
    public ResponseEntity<AppointmentResponse> confirm(@PathVariable UUID id) {
        return ResponseEntity.ok(AppointmentResponse.from(appointmentService.confirm(id)));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<AppointmentResponse> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(AppointmentResponse.from(appointmentService.cancel(id)));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<AppointmentResponse> complete(@PathVariable UUID id) {
        return ResponseEntity.ok(AppointmentResponse.from(appointmentService.complete(id)));
    }
}
