package com.mssys.retail.query.infra.persistence.adapter;

import com.mssys.retail.query.application.ports.out.InventoryActivityRepositoryPort;
import com.mssys.retail.query.domain.model.InventoryActivityView;
import com.mssys.retail.query.infra.persistence.repository.InventoryActivityJpa;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class InventoryActivityRepositoryAdapter implements InventoryActivityRepositoryPort {

    private final InventoryActivityJpa jpa;

    @Override
    public Page<InventoryActivityView> list(String sku,
                                            UUID warehouseId,
                                            String eventType,
                                            LocalDateTime from,
                                            LocalDateTime to,
                                            Pageable pageable) {
        return jpa.list(sku, warehouseId, eventType, from, to, pageable);
    }
}
