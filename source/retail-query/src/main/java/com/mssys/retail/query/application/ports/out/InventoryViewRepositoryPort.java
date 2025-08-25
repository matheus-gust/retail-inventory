package com.mssys.retail.query.application.ports.out;

import com.mssys.retail.query.domain.dto.InventoryBasicDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface InventoryViewRepositoryPort {
    Page<InventoryBasicDTO> list(String sku, UUID warehouseId, Pageable pageable);
    Optional<InventoryBasicDTO> bySkuAndWarehouse(String sku, UUID warehouseId);
}
