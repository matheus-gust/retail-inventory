package com.mssys.retail.query.application.ports.in.inventory;

import com.mssys.retail.query.domain.dto.InventoryBasicDTO;

import java.util.Optional;
import java.util.UUID;

public interface GetInventoryBySkuAndWarehouseUseCase {
    Optional<InventoryBasicDTO> bySkuAndWarehouse(String sku, UUID warehouseId);
}
