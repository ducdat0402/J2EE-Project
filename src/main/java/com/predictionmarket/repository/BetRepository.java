package com.predictionmarket.repository;

import com.predictionmarket.model.entity.Bet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BetRepository extends JpaRepository<Bet, Long> {

    List<Bet> findByUserId(Long userId);

    Page<Bet> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<Bet> findByMarketId(Long marketId);

    List<Bet> findByOutcomeId(Long outcomeId);
}
