package com.predictionmarket.model.dto.response;

import com.predictionmarket.model.entity.Market;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarketResponse {

    private Long id;
    private String title;
    private String description;
    private Long categoryId;
    private String categoryName;
    private Long creatorId;
    private String creatorUsername;
    private LocalDateTime closeTime;
    private Market.Status status;
    private Long resolvedOutcomeId;
    private LocalDateTime createdAt;
    private List<OutcomeResponse> outcomes;
}
