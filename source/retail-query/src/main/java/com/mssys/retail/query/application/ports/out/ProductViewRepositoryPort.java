package com.mssys.retail.query.application.ports.out;

import com.mssys.retail.query.domain.dto.ProductBasicDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ProductViewRepositoryPort {
    Page<ProductBasicDTO> list(Pageable pageable);
    Optional<ProductBasicDTO> bySku(String sku);
}
