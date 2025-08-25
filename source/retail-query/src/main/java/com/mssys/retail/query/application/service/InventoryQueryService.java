package com.mssys.retail.query.application.service;

import com.mssys.retail.query.application.ports.in.inventory.GetInventoryBySkuAndWarehouseUseCase;
import com.mssys.retail.query.application.ports.in.inventory.ListInventoriesUseCase;
import com.mssys.retail.query.application.ports.out.InventoryViewRepositoryPort;
import com.mssys.retail.query.domain.dto.InventoryBasicDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryQueryService implements ListInventoriesUseCase, GetInventoryBySkuAndWarehouseUseCase {

    private final InventoryViewRepositoryPort repo;

    @Override
    public Page<InventoryBasicDTO> list(String sku, UUID warehouseId, Pageable pageable){
        return repo.list(sku, warehouseId, pageable);
    }
    @Override
    public Optional<InventoryBasicDTO> bySkuAndWarehouse(String sku, UUID warehouseId){
        return repo.bySkuAndWarehouse(sku, warehouseId);
    }
}