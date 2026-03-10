package com.predictionmarket.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OutcomeResponse {

    private Long id;
    private String title;
    private BigDecimal totalStaked;
    /** Decimal odds: totalPool / totalStaked */
    private BigDecimal odds;
    /** Implied probability as percentage (0-100) */
    private BigDecimal probabilityPercent;
}
