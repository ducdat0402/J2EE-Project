package com.predictionmarket.model.dto.response;

import com.predictionmarket.model.entity.Bet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BetResponse {

    private Long id;
    private Long userId;
    private Long marketId;
    private String marketTitle;
    private Long outcomeId;
    private String outcomeTitle;
    private BigDecimal amount;
    private BigDecimal payout;
    private Bet.BetStatus status;
    private LocalDateTime createdAt;
    /** User balance after placing bet (for placeBet response) */
    private BigDecimal newBalance;
    /** Estimated payout if this outcome wins (for placeBet response) */
    private BigDecimal estimatedPayout;
}
