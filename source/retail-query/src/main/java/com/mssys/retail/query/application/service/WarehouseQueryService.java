package com.mssys.retail.query.application.service;

import com.mssys.retail.query.application.ports.in.warehouse.GetWarehouseUseCase;
import com.mssys.retail.query.application.ports.in.warehouse.ListWarehousesUseCase;
import com.mssys.retail.query.application.ports.out.WarehouseViewRepositoryPort;
import com.mssys.retail.query.domain.dto.WarehouseBasicDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WarehouseQueryService implements ListWarehousesUseCase, GetWarehouseUseCase {

    private final WarehouseViewRepositoryPort repo;

    @Override
    public Page<WarehouseBasicDTO> list(Pageable pageable){
        return repo.list(pageable);
    }
    @Override
    public Optional<WarehouseBasicDTO> byId(UUID id){
        return repo.byId(id);
    }
}