package com.mssys.retail.query.infra.persistence.repository;

import com.mssys.retail.query.domain.model.ProductView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface ProductViewJpa extends JpaRepository<ProductView, UUID> {

    @Query("""
        select p
          from ProductView p
         where (:q is null or lower(p.name) like lower(concat('%', :q, '%'))
                or lower(p.category) like lower(concat('%', :q, '%'))
                or lower(p.brand) like lower(concat('%', :q, '%'))
                or lower(p.sku) = lower(:q))
           and (:category is null or p.category = :category)
           and (:brand    is null or p.brand    = :brand)
           and (:pmin     is null or p.priceAmount >= :pmin)
           and (:pmax     is null or p.priceAmount <= :pmax)
         order by p.name asc
    """)
    Page<ProductView> page(@Param("q") String q,
                                   @Param("category") String category,
                                   @Param("brand") String brand,
                                   @Param("pmin") BigDecimal priceMin,
                                   @Param("pmax") BigDecimal priceMax,
                                   Pageable pageable);

    @Query("""
        select p from ProductView p
         where lower(p.sku) = lower(:sku)
    """)
    Optional<ProductView> findBySku(@Param("sku") String sku);

    @Query("select p from ProductView p where p.id = :id")
    Optional<ProductView> findById(@Param("id") UUID id);
}
