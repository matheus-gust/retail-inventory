package com.mssys.retail.command.infra.persistence.repository;

import com.mssys.retail.command.infra.persistence.entity.WarehouseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface WarehouseJpaRepository extends JpaRepository<WarehouseEntity, UUID> { }
