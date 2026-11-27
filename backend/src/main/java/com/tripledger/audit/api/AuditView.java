package com.tripledger.audit.api;

import com.tripledger.audit.domain.AuditEvent;
import java.time.LocalDateTime;

public record AuditView(Long id, Long actorId, String actorName, String action,
                        String entityType, Long entityId, String message, LocalDateTime createdAt) {
    public static AuditView from(AuditEvent event) {
        return new AuditView(event.getId(), event.getActorId(), event.getActorName(), event.getAction(),
                event.getEntityType(), event.getEntityId(), event.getMessage(), event.getCreatedAt());
    }
}
