package com.predictionmarket.model.dto.response;

import com.predictionmarket.model.entity.Transaction;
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
public class TransactionResponse {

    private Long id;
    private Long userId;
    private Transaction.Type type;
    private BigDecimal amount;
    private Long refId;
    private String note;
    private LocalDateTime createdAt;
}
