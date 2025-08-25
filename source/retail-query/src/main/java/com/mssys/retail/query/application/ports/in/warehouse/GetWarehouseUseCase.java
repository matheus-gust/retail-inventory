package com.mssys.retail.query.application.ports.in.warehouse;

import com.mssys.retail.query.domain.dto.WarehouseBasicDTO;

import java.util.Optional;
import java.util.UUID;

public interface GetWarehouseUseCase {
    Optional<WarehouseBasicDTO> byId(UUID id);
}
