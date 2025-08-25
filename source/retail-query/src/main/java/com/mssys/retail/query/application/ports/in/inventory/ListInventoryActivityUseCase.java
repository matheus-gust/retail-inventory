package com.mssys.retail.query.application.ports.in;

import com.mssys.retail.query.domain.dto.InventoryActivityDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.UUID;

public interface ListInventoryActivityUseCase {
    Page<InventoryActivityDTO> list(String sku,
                                    UUID warehouseId,
                                    String eventType,          // ex.: STOCK_RESERVED
                                    LocalDateTime from,        // início (inclusive)
                                    LocalDateTime to,          // fim (inclusive)
                                    Pageable pageable);
}
