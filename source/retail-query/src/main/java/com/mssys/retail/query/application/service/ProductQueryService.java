package com.mssys.retail.query.application.service;

import com.mssys.retail.query.application.ports.in.product.GetProductBySkuUseCase;
import com.mssys.retail.query.application.ports.in.product.ListProductsUseCase;
import com.mssys.retail.query.application.ports.out.ProductViewRepositoryPort;
import com.mssys.retail.query.domain.dto.ProductBasicDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductQueryService implements ListProductsUseCase, GetProductBySkuUseCase {

    private final ProductViewRepositoryPort repo;

    @Override
    public Page<ProductBasicDTO> list(Pageable pageable){
        return repo.list(pageable);
    }
    @Override
    public Optional<ProductBasicDTO> bySku(String sku){
        return repo.bySku(sku);
    }
}