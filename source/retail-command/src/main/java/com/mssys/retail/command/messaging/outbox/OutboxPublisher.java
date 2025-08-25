package com.mssys.retail.command.messaging.outbox;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mssys.retail.command.application.ports.in.messaging.DomainEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OutboxPublisher {
    private final OutboxRepository repo;
    private final DomainEventPublisher domainEventPublisher;
    private final ObjectMapper om;
    private final String instanceId = UUID.randomUUID().toString();

    public OutboxPublisher(OutboxRepository repo, DomainEventPublisher domainEventPublisher, ObjectMapper om) {
        this.repo = repo;
        this.domainEventPublisher = domainEventPublisher;
        this.om = om;
    }

    public int publishPending() {
        List<OutboxEventEntity> batch = claimBatch(50);
        int success = 0;

        for (OutboxEventEntity e : batch) {
            try {
                JsonNode payload = om.readTree(e.getPayloadJson());
                domainEventPublisher.publishRaw(
                        Optional.ofNullable(e.getTopic()).orElse("domain-events"),
                        e.getEventKey(),
                        e.getEventType(),
                        payload
                );

                markPublished(e.getId());
                success++;
            } catch (Exception ex) {
                markFailed(e.getId(), rootCause(ex));
            }
        }
        return success;
    }

    @Transactional
    protected List<OutboxEventEntity> claimBatch(int limit) {
        List<OutboxEventEntity> locked = repo.lockNextBatch(limit);
        if (locked.isEmpty()) return locked;
        repo.claimByIds(
                locked.stream().map(OutboxEventEntity::getId).toList(),
                instanceId,
                Instant.now()
        );
        return locked;
    }

    @Transactional
    protected void markPublished(UUID id) {
        repo.markPublished(id, Instant.now());
    }

    @Transactional
    protected void markFailed(UUID id, String err) {
        repo.markFailed(id, err);
    }

    private static String rootCause(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null) c = c.getCause();
        return (c.getMessage() != null && c.getMessage().length() > 500)
                ? c.getMessage().substring(0, 500)
                : String.valueOf(c.getMessage());
    }
}
