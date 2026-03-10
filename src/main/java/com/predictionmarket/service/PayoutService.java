package com.predictionmarket.service;

import com.predictionmarket.exception.AppException;
import com.predictionmarket.exception.ErrorCode;
import com.predictionmarket.model.dto.response.MarketResponse;
import com.predictionmarket.model.entity.Bet;
import com.predictionmarket.model.entity.Market;
import com.predictionmarket.model.entity.Outcome;
import com.predictionmarket.model.entity.Transaction;
import com.predictionmarket.repository.BetRepository;
import com.predictionmarket.repository.MarketRepository;
import com.predictionmarket.repository.OutcomeRepository;
import com.predictionmarket.repository.TransactionRepository;
import com.predictionmarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PayoutService {

    private static final BigDecimal HOUSE_TAKE = new BigDecimal("0.97"); // 97% to winners

    private final MarketRepository marketRepository;
    private final OutcomeRepository outcomeRepository;
    private final BetRepository betRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final MarketService marketService;

    @Transactional
    public MarketResponse resolveMarket(Long marketId, Long winningOutcomeId) {
        Market market = marketRepository.findById(marketId)
                .orElseThrow(() -> new AppException(ErrorCode.MARKET_NOT_FOUND));
        if (market.getStatus() == Market.Status.RESOLVED) {
            throw new AppException(ErrorCode.MARKET_ALREADY_RESOLVED);
        }
        Outcome winningOutcome = outcomeRepository.findById(winningOutcomeId)
                .orElseThrow(() -> new AppException(ErrorCode.OUTCOME_NOT_FOUND));
        if (!winningOutcome.getMarket().getId().equals(marketId)) {
            throw new AppException(ErrorCode.OUTCOME_NOT_IN_MARKET);
        }

        List<Outcome> outcomes = outcomeRepository.findByMarketId(marketId);
        BigDecimal totalPool = outcomes.stream()
                .map(Outcome::getTotalStaked)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal stakedOnWinner = winningOutcome.getTotalStaked() != null
                ? winningOutcome.getTotalStaked()
                : BigDecimal.ZERO;

        List<Bet> winningBets = betRepository.findByOutcomeId(winningOutcomeId);
        for (Bet bet : winningBets) {
            BigDecimal payout = BigDecimal.ZERO;
            if (stakedOnWinner.compareTo(BigDecimal.ZERO) > 0) {
                payout = bet.getAmount()
                        .multiply(totalPool)
                        .divide(stakedOnWinner, 2, RoundingMode.HALF_UP)
                        .multiply(HOUSE_TAKE);
            }
            bet.getUser().setBalance(bet.getUser().getBalance().add(payout));
            userRepository.save(bet.getUser());
            bet.setStatus(Bet.BetStatus.WON);
            bet.setPayout(payout);
            betRepository.save(bet);
            Transaction tx = Transaction.builder()
                    .user(bet.getUser())
                    .type(Transaction.Type.PAYOUT)
                    .amount(payout)
                    .refId(bet.getId())
                    .note("Payout for market: " + market.getTitle())
                    .build();
            transactionRepository.save(tx);
        }

        List<Bet> allBets = betRepository.findByMarketId(marketId);
        for (Bet bet : allBets) {
            if (bet.getStatus() == Bet.BetStatus.PENDING) {
                bet.setStatus(Bet.BetStatus.LOST);
                betRepository.save(bet);
            }
        }

        market.setStatus(Market.Status.RESOLVED);
        market.setResolvedOutcome(winningOutcome);
        marketRepository.save(market);

        return marketService.findById(marketId);
    }
}
