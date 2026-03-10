package com.predictionmarket.repository;

import com.predictionmarket.model.entity.Outcome;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutcomeRepository extends JpaRepository<Outcome, Long> {

    List<Outcome> findByMarketId(Long marketId);
}
