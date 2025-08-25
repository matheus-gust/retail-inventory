package com.mssys.retail.query.infra.persistence.repository;

import com.mssys.retail.query.domain.model.InventoryActivityView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.UUID;

public interface InventoryActivityJpa extends JpaRepository<InventoryActivityView, UUID> {

    @Query("""
        select a
          from InventoryActivityView a
         where (:sku is null or a.productSku = :sku)
           and (:warehouseId is null or a.warehouseId = :warehouseId)
           and (:from is null or a.occurredAt >= :from)
           and (:to   is null or a.occurredAt <= :to)
         order by a.occurredAt desc
    """)
    Page<InventoryActivityView> list(@Param("sku") String sku,
                                             @Param("warehouseId") UUID warehouseId,
                                             @Param("from") LocalDateTime from,
                                             @Param("to") LocalDateTime to,
                                             Pageable pageable);

    @Query("""
        select a
          from InventoryActivityView a
         where (:sku is null or a.productSku = :sku)
           and (:warehouseId is null or a.warehouseId = :warehouseId)
           and (:eventType is null or a.eventType = :eventType)
           and (:from is null or a.occurredAt >= :from)
           and (:to   is null or a.occurredAt <= :to)
         order by a.occurredAt desc
    """)
    Page<InventoryActivityView> list(@Param("sku") String sku,
                                             @Param("warehouseId") UUID warehouseId,
                                             @Param("eventType") String eventType,
                                             @Param("from") LocalDateTime from,
                                             @Param("to") LocalDateTime to,
                                             Pageable pageable);
}
