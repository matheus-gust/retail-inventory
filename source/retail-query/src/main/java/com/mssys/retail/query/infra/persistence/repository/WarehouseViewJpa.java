package com.mssys.retail.query.infra.persistence.repository;

import com.mssys.retail.query.domain.model.WarehouseView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface WarehouseViewJpa extends JpaRepository<WarehouseView, UUID> {

    @Query("""
        select w
          from WarehouseView w
         where (:q     is null or lower(w.name) like lower(concat('%', :q, '%'))
                        or lower(w.address)   like lower(concat('%', :q, '%')))
           and (:city  is null or w.city  = :city)
           and (:state is null or w.state = :state)
         order by w.name asc
    """)
    Page<WarehouseView> pageExplicit(@Param("q") String q,
                                     @Param("city") String city,
                                     @Param("state") String state,
                                     Pageable pageable);

    @Query("select w from WarehouseView w where w.id = :id")
    Optional<WarehouseView> byIdExplicit(@Param("id") UUID id);

    @Query("""
        select w
          from WarehouseView w
         where (:city is null or w.city = :city)
           and (:state is null or w.state = :state)
         order by w.city asc, w.name asc
    """)
    Page<WarehouseView> byRegionExplicit(@Param("city") String city,
                                         @Param("state") String state,
                                         Pageable pageable);
}
