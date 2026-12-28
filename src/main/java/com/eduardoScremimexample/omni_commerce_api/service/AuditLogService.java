package com.eduardoScremimexample.omni_commerce_api.service;

import com.eduardoScremimexample.omni_commerce_api.document.AuditLog;
import com.eduardoScremimexample.omni_commerce_api.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public List<AuditLog> findByEntityId(String entityId) {
        return auditLogRepository.findByEntityIdOrderByTimestampDesc(entityId);
    }
}
