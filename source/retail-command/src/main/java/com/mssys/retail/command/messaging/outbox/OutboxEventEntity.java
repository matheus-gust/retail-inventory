package com.mssys.retail.command.messaging.outbox;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Value;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "outbox")
public class OutboxEventEntity {
    @Id
    @GeneratedValue
    private UUID id;

    private String topic;
    private String eventKey;
    @Lob
    private String payloadJson;
    private String eventType;

    private Instant occurredAt;

    private boolean published;
    private Instant publishedAt;
    private Integer attempts = 0;
    private String lastError;

    private String claimedBy;
    private Instant claimedAt;

}
