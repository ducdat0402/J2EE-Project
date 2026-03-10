package com.predictionmarket.model.dto.response;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Value
@Builder
public class ChatMessageResponse {
    Long id;
    String username;
    String content;
    LocalDateTime createdAt;
}

