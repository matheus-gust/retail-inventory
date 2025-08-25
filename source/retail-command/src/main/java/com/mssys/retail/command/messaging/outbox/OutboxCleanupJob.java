package com.mssys.retail.command.messaging.outbox;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxCleanupJob {
    private final OutboxPublisher publisher;

    public OutboxCleanupJob(OutboxPublisher publisher) {
        this.publisher = publisher;
    }

    @Scheduled(fixedDelayString = "${app.outbox.fixedDelayMillis:3000}")
    @Transactional
    public void flushOutbox() { publisher.publishPending(); }
}
