package com.predictionmarket.model.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResolveRequest {

    @NotNull(message = "Winning outcome ID is required")
    private Long winningOutcomeId;
}
