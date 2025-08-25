package com.mssys.retail.query.infra.messaging;

import com.mssys.retail.query.domain.model.ProcessedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class IdempotentEventService {
    private final ProcessedEventRepository repo;

    @Transactional(readOnly = true)
    public boolean alreadyProcessed(String topic, Integer partition, Long offset) {
        return repo.existsByTopicAndPartitionIdAndOffsetValue(topic, partition, offset);
    }

    @Transactional
    public void markProcessed(String topic, Integer partition, Long offset) {
        var evt = ProcessedEvent.builder()
                .topic(topic)
                .partitionId(partition)
                .offsetValue(offset)
                .build();
        repo.save(evt);
    }
}
