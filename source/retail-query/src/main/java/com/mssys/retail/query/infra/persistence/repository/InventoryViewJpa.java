package com.mssys.retail.query.infra.persistence.repository;

import com.mssys.retail.query.domain.model.InventoryView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface InventoryViewJpa extends JpaRepository<InventoryView, UUID> {

    @Query("""
        select i
          from InventoryView i
         where (:sku is null or i.productSku = :sku)
           and (:warehouseId is null or i.warehouseId = :warehouseId)
    """)
    Page<InventoryView> page(@Param("sku") String sku,
                                     @Param("warehouseId") UUID warehouseId,
                                     Pageable pageable);

    @Query("""
        select i
          from InventoryView i
         where i.productSku = :sku
           and i.warehouseId = :warehouseId
    """)
    Optional<InventoryView> findBySkuAndWarehouse(@Param("sku") String sku,
                                                  @Param("warehouseId") UUID warehouseId);

    @Query("""
        select i
          from InventoryView i
         where i.productId = :productId
           and i.warehouseId = :warehouseId
    """)
    Optional<InventoryView> findByProductAndWarehouse(@Param("productId") String sku,
                                                  @Param("warehouseId") UUID warehouseId);

    @Query("""
        select i
          from InventoryView i
         where (i.quantityAvailable - i.quantityReserved) < coalesce(i.minimumStockLevel, 0)
           and (:warehouseId is null or i.warehouseId = :warehouseId)
         order by (i.quantityAvailable - i.quantityReserved) asc
    """)
    Page<InventoryView> listLowStockByWarehouse(@Param("warehouseId") UUID warehouseId,
                                                Pageable pageable);

    @Query("""
        select i
          from InventoryView i
         where i.expirationDate between :from and :to
         order by i.expirationDate asc
    """)
    Page<InventoryView> findByExpiringBetween(@Param("from") LocalDateTime from,
                                              @Param("to") LocalDateTime to,
                                              Pageable pageable);
}
