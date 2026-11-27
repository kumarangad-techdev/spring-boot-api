package com.tripledger.audit.application;

import com.tripledger.audit.api.AuditView;
import com.tripledger.audit.domain.AuditEvent;
import com.tripledger.audit.infrastructure.AuditEventRepository;
import com.tripledger.identity.application.AccessPolicy;
import com.tripledger.identity.domain.User;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AuditLogService {
    private final AuditEventRepository events;
    private final AccessPolicy accessPolicy;
    public AuditLogService(AuditEventRepository events, AccessPolicy accessPolicy) {
        this.events = events;
        this.accessPolicy = accessPolicy;
    }

    public void record(User actor, String action, String entityType, Long entityId, String message) {
        AuditEvent event = new AuditEvent();
        event.setActorId(actor.getId());
        event.setActorName(actor.getFullName());
        event.setAction(action);
        event.setEntityType(entityType);
        event.setEntityId(entityId);
        event.setMessage(message);
        events.save(event);
    }

    public List<AuditView> recentFor(User actor) {
        List<AuditEvent> result = accessPolicy.isManager(actor)
                ? events.findTop12ByOrderByCreatedAtDesc()
                : events.findTop12ByActorIdOrderByCreatedAtDesc(actor.getId());
        return result.stream().map(AuditView::from).toList();
    }
}
