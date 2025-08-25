package com.mssys.retail.query.application.service;

import com.mssys.retail.query.application.ports.in.ListInventoryActivityUseCase;
import com.mssys.retail.query.application.ports.out.InventoryActivityRepositoryPort;
import com.mssys.retail.query.domain.dto.InventoryActivityDTO;
import com.mssys.retail.query.infra.mapper.InventoryActivityManualMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryActivityService implements ListInventoryActivityUseCase {

    private final InventoryActivityRepositoryPort repo;
    private final InventoryActivityManualMapper mapper;

    @Override
    public Page<InventoryActivityDTO> list(String sku,
                                           UUID warehouseId,
                                           String eventType,
                                           LocalDateTime from,
                                           LocalDateTime to,
                                           Pageable pageable) {
        return mapper.toPage(repo.list(sku, warehouseId, eventType, from, to, pageable));
    }
}

