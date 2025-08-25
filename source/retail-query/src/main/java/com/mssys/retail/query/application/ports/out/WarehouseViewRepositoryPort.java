package com.mssys.retail.query.application.ports.out;

import com.mssys.retail.query.domain.dto.WarehouseBasicDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface WarehouseViewRepositoryPort {
    Page<WarehouseBasicDTO> list(Pageable pageable);
    Optional<WarehouseBasicDTO> byId(UUID id);
}
