package com.mssys.retail.shared.events;


import java.time.Instant;
import java.util.UUID;

public interface DomainEvent<T> {
    UUID eventId();
    String eventType();
    UUID aggregateId();
    Instant occurredAt();
    String payload();
}
