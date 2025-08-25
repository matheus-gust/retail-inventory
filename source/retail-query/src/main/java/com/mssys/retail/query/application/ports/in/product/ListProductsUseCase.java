package com.mssys.retail.query.application.ports.in.product;

import com.mssys.retail.query.domain.dto.ProductBasicDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface ListProductsUseCase {
    Page<ProductBasicDTO> list(Pageable pageable);
}
