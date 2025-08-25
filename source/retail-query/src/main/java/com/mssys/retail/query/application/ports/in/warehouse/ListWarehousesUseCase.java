package com.mssys.retail.query.application.ports.in.warehouse;

import com.mssys.retail.query.domain.dto.WarehouseBasicDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ListWarehousesUseCase {
    Page<WarehouseBasicDTO> list(Pageable pageable);
}
