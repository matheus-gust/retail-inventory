package com.mssys.retail.command.messaging.outbox;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.*;

public interface OutboxRepository extends JpaRepository<OutboxEventEntity, UUID> {

    @Query(
            value = """
        SELECT *
        FROM outbox
        WHERE published = false
          AND (claimed_by IS NULL OR claimed_at < NOW() - INTERVAL '5 minutes')
        ORDER BY occurred_at ASC
        FOR UPDATE SKIP LOCKED
        LIMIT :limit
      """,
            nativeQuery = true
    )
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<OutboxEventEntity> lockNextBatch(@Param("limit") int limit);

    @Modifying
    @Query("UPDATE OutboxEventEntity o SET o.claimedBy = :instanceId, o.claimedAt = :now WHERE o.id IN :ids")
    int claimByIds(@Param("ids") List<UUID> ids,
                   @Param("instanceId") String instanceId,
                   @Param("now") Instant now);

    @Modifying
    @Query("UPDATE OutboxEventEntity o SET o.published = true, o.publishedAt = :now, o.lastError = NULL WHERE o.id = :id")
    int markPublished(@Param("id") UUID id, @Param("now") Instant now);

    @Modifying
    @Query("UPDATE OutboxEventEntity o SET o.attempts = o.attempts + 1, o.lastError = :err WHERE o.id = :id")
    int markFailed(@Param("id") UUID id, @Param("err") String err);
}
