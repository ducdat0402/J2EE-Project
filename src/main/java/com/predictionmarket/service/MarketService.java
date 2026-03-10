package com.predictionmarket.service;

import com.predictionmarket.exception.AppException;
import com.predictionmarket.exception.ErrorCode;
import com.predictionmarket.mapper.MarketMapper;
import com.predictionmarket.model.dto.request.MarketRequest;
import com.predictionmarket.model.dto.response.MarketResponse;
import com.predictionmarket.model.dto.response.OutcomeResponse;
import com.predictionmarket.model.entity.Market;
import com.predictionmarket.model.entity.Outcome;
import com.predictionmarket.model.entity.User;
import com.predictionmarket.repository.CategoryRepository;
import com.predictionmarket.repository.MarketRepository;
import com.predictionmarket.repository.OutcomeRepository;
import com.predictionmarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MarketService {

    private final MarketRepository marketRepository;
    private final OutcomeRepository outcomeRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final MarketMapper marketMapper;

    public Page<MarketResponse> findAll(Long categoryId, Market.Status status, Pageable pageable) {
        Page<Market> page = (categoryId != null || status != null)
                ? marketRepository.findByCategoryAndStatus(categoryId, status, pageable)
                : marketRepository.findAll(pageable);
        return page.map(this::toResponseWithOutcomes);
    }

    public MarketResponse findById(Long id) {
        Market market = marketRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.MARKET_NOT_FOUND));
        return toResponseWithOutcomes(market);
    }

    @Transactional
    public MarketResponse create(Long creatorId, MarketRequest request) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        var category = request.getCategoryId() != null
                ? categoryRepository.findById(request.getCategoryId()).orElse(null)
                : null;
        Market market = Market.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(category)
                .creator(creator)
                .closeTime(request.getCloseTime())
                .status(Market.Status.OPEN)
                .build();
        market = marketRepository.save(market);
        for (MarketRequest.OutcomeOption opt : request.getOutcomes()) {
            Outcome outcome = Outcome.builder()
                    .market(market)
                    .title(opt.getTitle())
                    .build();
            outcomeRepository.save(outcome);
            market.getOutcomes().add(outcome);
        }
        return toResponseWithOutcomes(market);
    }

    private MarketResponse toResponseWithOutcomes(Market market) {
        MarketResponse resp = marketMapper.toResponse(market);
        List<Outcome> outcomes = market.getOutcomes() != null && !market.getOutcomes().isEmpty()
                ? market.getOutcomes()
                : outcomeRepository.findByMarketId(market.getId());
        BigDecimal totalPool = outcomes.stream()
                .map(Outcome::getTotalStaked)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<OutcomeResponse> outcomeResponses = outcomes.stream()
                .map(o -> toOutcomeResponse(o, totalPool))
                .collect(Collectors.toList());
        resp.setOutcomes(outcomeResponses);
        return resp;
    }

    private OutcomeResponse toOutcomeResponse(Outcome o, BigDecimal totalPool) {
        BigDecimal staked = o.getTotalStaked() != null ? o.getTotalStaked() : BigDecimal.ZERO;
        BigDecimal odds = BigDecimal.ZERO;
        BigDecimal probabilityPercent = BigDecimal.ZERO;
        if (staked.compareTo(BigDecimal.ZERO) > 0 && totalPool.compareTo(BigDecimal.ZERO) > 0) {
            odds = totalPool.divide(staked, 4, RoundingMode.HALF_UP);
            probabilityPercent = staked.multiply(BigDecimal.valueOf(100)).divide(totalPool, 2, RoundingMode.HALF_UP);
        }
        return OutcomeResponse.builder()
                .id(o.getId())
                .title(o.getTitle())
                .totalStaked(staked)
                .odds(odds)
                .probabilityPercent(probabilityPercent)
                .build();
    }
}
