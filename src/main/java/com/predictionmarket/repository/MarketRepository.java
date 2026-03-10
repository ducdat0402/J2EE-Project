package com.predictionmarket.repository;

import com.predictionmarket.model.entity.Market;
import com.predictionmarket.model.entity.Market.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MarketRepository extends JpaRepository<Market, Long> {

    Page<Market> findByCategoryId(Long categoryId, Pageable pageable);

    Page<Market> findByStatus(Status status, Pageable pageable);

    @Query("SELECT m FROM Market m WHERE (:categoryId IS NULL OR m.category.id = :categoryId) " +
           "AND (:status IS NULL OR m.status = :status)")
    Page<Market> findByCategoryAndStatus(@Param("categoryId") Long categoryId,
                                          @Param("status") Status status,
                                          Pageable pageable);
}
