package com.predictionmarket.model.dto.response;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Value
@Builder
public class StatusCommentResponse {
    Long id;
    Long userId;
    String username;
    String content;
    LocalDateTime createdAt;
}

