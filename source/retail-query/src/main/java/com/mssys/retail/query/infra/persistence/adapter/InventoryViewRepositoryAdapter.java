package com.mssys.retail.query.infra.persistence.adapter;

import com.mssys.retail.query.application.ports.out.InventoryViewRepositoryPort;
import com.mssys.retail.query.domain.dto.InventoryBasicDTO;
import com.mssys.retail.query.infra.mapper.InventoryViewManualMapper;
import com.mssys.retail.query.infra.persistence.repository.InventoryViewJpa;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class InventoryViewRepositoryAdapter implements InventoryViewRepositoryPort {

    private final InventoryViewJpa jpa;
    private final InventoryViewManualMapper mapper;

    @Override public Page<InventoryBasicDTO> list(String sku, UUID warehouseId, Pageable pageable){
        return mapper.toPage(jpa.page(sku, warehouseId, pageable));
    }
    @Override public Optional<InventoryBasicDTO> bySkuAndWarehouse(String sku, UUID warehouseId){
        return mapper.toDto(jpa.findBySkuAndWarehouse(sku, warehouseId));
    }
}
