package com.mssys.retail.shared.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public final class DomainEventFactory {
    private DomainEventFactory() {}

    private static ObjectMapper om = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);;

    public static DomainEvent wrap(DomainEventType type,
                                   UUID aggregateId,
                                   Object payload) {
        try {
            String json = om.writeValueAsString(payload);
            Instant occurredAt = extractOccurredAt(payload).orElse(Instant.now());
            return new DomainEventMessage(
                    UUID.randomUUID(),
                    type.value(),
                    aggregateId,
                    occurredAt,
                    json
            );
        } catch (Exception e) {
            throw new IllegalStateException("Failed to wrap domain event", e);
        }
    }

    private static Optional<Instant> extractOccurredAt(Object payload) {
        try {
            Method m = payload.getClass().getMethod("getOccurredAt");
            Object v = m.invoke(payload);
            return Optional.ofNullable((Instant) v);
        } catch (Exception ignore) {
            return Optional.empty();
        }
    }
}
