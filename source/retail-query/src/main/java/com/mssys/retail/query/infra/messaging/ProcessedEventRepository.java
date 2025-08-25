package com.mssys.retail.query.infra.messaging;

import com.mssys.retail.query.domain.model.ProcessedEvent;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, UUID> {

    @Query("""
        select (count(e) > 0)
          from ProcessedEvent e
         where e.topic = :topic
           and e.partitionId = :partitionId
           and e.offsetValue = :offsetValue
    """)
    boolean exists(@Param("topic") String topic,
                   @Param("partitionId") Integer partitionId,
                   @Param("offsetValue") Long offsetValue);

    boolean existsByTopicAndPartitionIdAndOffsetValue(String topic,
                                                      Integer partitionId,
                                                      Long offsetValue);
}
