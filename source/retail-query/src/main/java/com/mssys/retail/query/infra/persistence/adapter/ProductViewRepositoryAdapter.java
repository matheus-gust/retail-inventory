package com.mssys.retail.query.infra.persistence.adapter;

import com.mssys.retail.query.application.ports.out.ProductViewRepositoryPort;
import com.mssys.retail.query.domain.dto.ProductBasicDTO;
import com.mssys.retail.query.infra.mapper.ProductViewManualMapper;
import com.mssys.retail.query.infra.persistence.repository.ProductViewJpa;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductViewRepositoryAdapter implements ProductViewRepositoryPort {

    private final ProductViewJpa jpa;
    private final ProductViewManualMapper mapper;

    @Override
    public Page<ProductBasicDTO> list(Pageable pageable){
        return mapper.toPage(jpa.page(null, null, null, null, null, pageable));
    }
    @Override
    public Optional<ProductBasicDTO> bySku(String sku){
        return mapper.toDto(jpa.findBySku(sku));
    }
}
