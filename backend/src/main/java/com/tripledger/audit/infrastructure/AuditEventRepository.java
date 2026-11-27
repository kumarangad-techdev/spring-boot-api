package com.tripledger.audit.infrastructure;

import com.tripledger.audit.domain.AuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {
    List<AuditEvent> findTop12ByOrderByCreatedAtDesc();
    List<AuditEvent> findTop12ByActorIdOrderByCreatedAtDesc(Long actorId);
}
