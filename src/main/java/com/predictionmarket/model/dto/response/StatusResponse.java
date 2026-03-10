package com.predictionmarket.model.dto.response;

import com.predictionmarket.model.entity.StatusReaction;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Value
@Builder
public class StatusResponse {
    Long id;
    Long userId;
    String username;
    String content;
    LocalDateTime createdAt;
    long likeCount;
    long dislikeCount;
    long commentCount;
    StatusReaction.ReactionType myReaction;
}

