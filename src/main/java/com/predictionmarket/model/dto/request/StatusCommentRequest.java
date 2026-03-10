package com.predictionmarket.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class StatusCommentRequest {

    @NotBlank
    @Size(max = 500)
    private String content;
}

