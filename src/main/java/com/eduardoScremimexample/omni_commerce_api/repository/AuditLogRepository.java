package com.eduardoScremimexample.omni_commerce_api.repository;

import com.eduardoScremimexample.omni_commerce_api.document.AuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AuditLogRepository extends MongoRepository<AuditLog, String> {

    List<AuditLog> findByEntityIdOrderByTimestampDesc(String entityId);
}
