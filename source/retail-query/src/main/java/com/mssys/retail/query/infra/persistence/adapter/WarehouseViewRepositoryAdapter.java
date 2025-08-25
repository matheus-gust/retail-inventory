package com.mssys.retail.query.infra.persistence.adapter;

import com.mssys.retail.query.application.ports.out.WarehouseViewRepositoryPort;
import com.mssys.retail.query.domain.dto.WarehouseBasicDTO;
import com.mssys.retail.query.infra.mapper.WarehouseViewManualMapper;
import com.mssys.retail.query.infra.persistence.repository.WarehouseViewJpa;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class WarehouseViewRepositoryAdapter implements WarehouseViewRepositoryPort {

    private final WarehouseViewJpa jpa;
    private final WarehouseViewManualMapper mapper;

    @Override
    public Page<WarehouseBasicDTO> list(Pageable pageable){
        return mapper.toPage(jpa.pageExplicit(null, null, null, pageable));
    }
    @Override
    public Optional<WarehouseBasicDTO> byId(UUID id){
        return mapper.toDto(jpa.byIdExplicit(id));
    }
}
