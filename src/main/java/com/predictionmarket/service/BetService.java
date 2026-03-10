package com.predictionmarket.service;

import com.predictionmarket.exception.AppException;
import com.predictionmarket.exception.ErrorCode;
import com.predictionmarket.mapper.BetMapper;
import com.predictionmarket.model.dto.request.BetRequest;
import com.predictionmarket.model.dto.response.BetResponse;
import com.predictionmarket.model.entity.Bet;
import com.predictionmarket.model.entity.Market;
import com.predictionmarket.model.entity.Outcome;
import com.predictionmarket.model.entity.Transaction;
import com.predictionmarket.model.entity.User;
import com.predictionmarket.repository.BetRepository;
import com.predictionmarket.repository.MarketRepository;
import com.predictionmarket.repository.OutcomeRepository;
import com.predictionmarket.repository.TransactionRepository;
import com.predictionmarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BetService {

    private static final int ODDS_SCALE = 4;

    private final BetRepository betRepository;
    private final MarketRepository marketRepository;
    private final OutcomeRepository outcomeRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final BetMapper betMapper;

    @Transactional
    public BetResponse placeBet(Long userId, BetRequest request) {
        Market market = marketRepository.findById(request.getMarketId())
                .orElseThrow(() -> new AppException(ErrorCode.MARKET_NOT_FOUND));
        if (market.getStatus() != Market.Status.OPEN) {
            throw new AppException(ErrorCode.MARKET_CLOSED);
        }
        if (market.getCloseTime().isBefore(LocalDateTime.now())) {
            throw new AppException(ErrorCode.MARKET_CLOSED, "Market has expired");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (user.getBalance().compareTo(request.getAmount()) < 0) {
            throw new AppException(ErrorCode.INSUFFICIENT_BALANCE);
        }
        Outcome outcome = outcomeRepository.findById(request.getOutcomeId())
                .orElseThrow(() -> new AppException(ErrorCode.OUTCOME_NOT_FOUND));
        if (!outcome.getMarket().getId().equals(market.getId())) {
            throw new AppException(ErrorCode.OUTCOME_NOT_IN_MARKET);
        }

        user.setBalance(user.getBalance().subtract(request.getAmount()));
        userRepository.save(user);

        Bet bet = Bet.builder()
                .user(user)
                .market(market)
                .outcome(outcome)
                .amount(request.getAmount())
                .status(Bet.BetStatus.PENDING)
                .build();
        bet = betRepository.save(bet);

        BigDecimal newStaked = outcome.getTotalStaked().add(request.getAmount());
        outcome.setTotalStaked(newStaked);
        outcomeRepository.save(outcome);

        Transaction tx = Transaction.builder()
                .user(user)
                .type(Transaction.Type.BET)
                .amount(request.getAmount())
                .refId(bet.getId())
                .note("Bet on market: " + market.getTitle())
                .build();
        transactionRepository.save(tx);

        BetResponse response = betMapper.toResponse(bet);
        response.setNewBalance(user.getBalance());
        BigDecimal totalPool = outcomeRepository.findByMarketId(market.getId()).stream()
                .map(Outcome::getTotalStaked)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .add(request.getAmount());
        BigDecimal estimatedPayout = newStaked.compareTo(BigDecimal.ZERO) > 0
                ? request.getAmount().multiply(totalPool).divide(newStaked, ODDS_SCALE, RoundingMode.HALF_UP).multiply(new BigDecimal("0.97"))
                : BigDecimal.ZERO;
        response.setEstimatedPayout(estimatedPayout);
        return response;
    }

    public List<BetResponse> getMyBets(Long userId) {
        return betRepository.findByUserId(userId).stream()
                .map(betMapper::toResponse)
                .collect(Collectors.toList());
    }

    public Page<BetResponse> getMyBets(Long userId, Pageable pageable) {
        return betRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(betMapper::toResponse);
    }

    public List<BetResponse> getBetsByMarket(Long marketId, Long userId) {
        List<Bet> bets = betRepository.findByMarketId(marketId);
        return bets.stream()
                .map(betMapper::toResponse)
                .collect(Collectors.toList());
    }
}
