package com.eduardoScremimexample.omni_commerce_api.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

@Document(collection = "audit_logs")
public class AuditLog {

    @Id
    private String id;

    private String eventType;
    private String entityId;
    private String actorId;
    private Instant timestamp;
    private Map<String, String> details;

    protected AuditLog() {
    }

    public AuditLog(String eventType, String entityId, String actorId, Map<String, String> details) {
        this.eventType = Objects.requireNonNull(eventType, "eventType must not be null");
        this.entityId = Objects.requireNonNull(entityId, "entityId must not be null");
        this.actorId = Objects.requireNonNull(actorId, "actorId must not be null");
        this.timestamp = Instant.now();
        this.details = Map.copyOf(Objects.requireNonNull(details, "details must not be null"));
    }

    public String getId() {
        return id;
    }

    public String getEventType() {
        return eventType;
    }

    public String getEntityId() {
        return entityId;
    }

    public String getActorId() {
        return actorId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public Map<String, String> getDetails() {
        return details;
    }
}
