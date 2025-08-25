package com.mssys.retail.query.infra.mapper;

import com.mssys.retail.query.domain.dto.ProductBasicDTO;
import com.mssys.retail.query.domain.model.ProductView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ProductViewManualMapper {

    public ProductBasicDTO toDto(ProductView v) {
        if (v == null) return null;
        return new ProductBasicDTO(
                v.getId(),
                v.getSku(),
                v.getName(),
                v.getCategory(),
                v.getBrand(),
                v.getPriceAmount(),
                v.getPriceCurrency()
        );
    }

    public Optional<ProductBasicDTO> toDto(Optional<ProductView> opt) {
        return opt == null ? Optional.empty() : opt.map(this::toDto);
    }

    public List<ProductBasicDTO> toDtos(List<ProductView> list) {
        return list == null ? List.of() : list.stream().map(this::toDto).toList();
    }

    public Page<ProductBasicDTO> toPage(Page<ProductView> page) {
        return page == null
                ? Page.empty()
                : new PageImpl<>(toDtos(page.getContent()), page.getPageable(), page.getTotalElements());
    }
}
