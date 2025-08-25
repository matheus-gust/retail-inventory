package com.mssys.retail.command.infra.persistence.repository;

import com.mssys.retail.command.infra.persistence.entity.InventoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface InventoryJpaRepository extends JpaRepository<InventoryEntity, UUID> {
    Optional<InventoryEntity> findByProductIdAndWarehouseId(UUID productId, UUID warehouseId);
    List<InventoryEntity> findByProductId(UUID productId);
    List<InventoryEntity> findByWarehouseId(UUID warehouseId);
}
