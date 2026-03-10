package com.predictionmarket.model.dto.response;

import com.predictionmarket.model.entity.User;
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
public class UserResponse {

    private Long id;
    private String username;
    private String email;
    private BigDecimal balance;
    private User.Role role;
    private LocalDateTime createdAt;
}
