package com.mssys.retail.query.application.ports.out;

import com.mssys.retail.query.domain.model.InventoryActivityView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.UUID;

public interface InventoryActivityRepositoryPort {
    Page<InventoryActivityView> list(String sku,
                                     UUID warehouseId,
                                     String eventType,
                                     LocalDateTime from,
                                     LocalDateTime to,
                                     Pageable pageable);
}
