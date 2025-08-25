package com.mssys.retail.query.application.ports.in.product;

import com.mssys.retail.query.domain.dto.ProductBasicDTO;

import java.util.Optional;

public interface GetProductBySkuUseCase {
    Optional<ProductBasicDTO> bySku(String sku);
}
