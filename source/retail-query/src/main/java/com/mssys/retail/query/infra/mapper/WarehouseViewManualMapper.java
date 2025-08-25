package com.mssys.retail.query.infra.mapper;

import com.mssys.retail.query.domain.dto.WarehouseBasicDTO;
import com.mssys.retail.query.domain.model.WarehouseView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class WarehouseViewManualMapper {

    public WarehouseBasicDTO toDto(WarehouseView v) {
        if (v == null) return null;
        return new WarehouseBasicDTO(
                v.getId(),
                v.getName(),
                v.getAddress(),
                v.getCity(),
                v.getState(),
                v.getCountry(),
                v.getPostalCode(),
                v.getPhone()
        );
    }

    public Optional<WarehouseBasicDTO> toDto(Optional<WarehouseView> opt) {
        return opt == null ? Optional.empty() : opt.map(this::toDto);
    }

    public List<WarehouseBasicDTO> toDtos(List<WarehouseView> list) {
        return list == null ? List.of() : list.stream().map(this::toDto).toList();
    }

    public Page<WarehouseBasicDTO> toPage(Page<WarehouseView> page) {
        return page == null
                ? Page.empty()
                : new PageImpl<>(toDtos(page.getContent()), page.getPageable(), page.getTotalElements());
    }
}
