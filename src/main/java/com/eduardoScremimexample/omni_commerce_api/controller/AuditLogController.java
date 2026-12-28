package com.eduardoScremimexample.omni_commerce_api.controller;

import com.eduardoScremimexample.omni_commerce_api.document.AuditLog;
import com.eduardoScremimexample.omni_commerce_api.service.AuditLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping("/{entityId}")
    public ResponseEntity<List<AuditLog>> findByEntityId(@PathVariable String entityId) {
        return ResponseEntity.ok(auditLogService.findByEntityId(entityId));
    }
}
