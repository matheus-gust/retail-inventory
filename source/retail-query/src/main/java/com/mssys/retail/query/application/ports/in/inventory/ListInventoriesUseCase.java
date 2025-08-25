package com.mssys.retail.query.application.ports.in.inventory;

import com.mssys.retail.query.domain.dto.InventoryBasicDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ListInventoriesUseCase {
    Page<InventoryBasicDTO> list(String sku, UUID warehouseId, Pageable pageable);
}
