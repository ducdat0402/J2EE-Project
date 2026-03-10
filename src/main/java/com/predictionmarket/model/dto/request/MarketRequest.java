package com.predictionmarket.model.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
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
public class MarketRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 500)
    private String title;

    @Size(max = 5000)
    private String description;

    private Long categoryId;

    @NotNull(message = "Close time is required")
    @Future(message = "Close time must be in the future")
    private LocalDateTime closeTime;

    @NotEmpty(message = "At least two outcomes are required")
    @Size(min = 2, max = 20)
    @Valid
    private List<OutcomeOption> outcomes;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OutcomeOption {
        @NotBlank
        @Size(max = 200)
        private String title;
    }
}
