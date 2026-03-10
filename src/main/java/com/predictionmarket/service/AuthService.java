package com.predictionmarket.service;

import com.predictionmarket.exception.AppException;
import com.predictionmarket.exception.ErrorCode;
import com.predictionmarket.mapper.UserMapper;
import com.predictionmarket.model.dto.request.LoginRequest;
import com.predictionmarket.model.dto.request.RegisterRequest;
import com.predictionmarket.model.dto.response.AuthResponse;
import com.predictionmarket.model.dto.response.UserResponse;
import com.predictionmarket.model.entity.Transaction;
import com.predictionmarket.model.entity.User;
import com.predictionmarket.repository.TransactionRepository;
import com.predictionmarket.repository.UserRepository;
import com.predictionmarket.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final BigDecimal BONUS_AMOUNT = new BigDecimal("1000.00");

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException(ErrorCode.USER_ALREADY_EXISTS, "Email already registered");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AppException(ErrorCode.USER_ALREADY_EXISTS, "Username already taken");
        }
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .balance(BONUS_AMOUNT)
                .role(User.Role.USER)
                .build();
        user = userRepository.save(user);
        Transaction bonus = Transaction.builder()
                .user(user)
                .type(Transaction.Type.BONUS)
                .amount(BONUS_AMOUNT)
                .note("Welcome bonus")
                .build();
        transactionRepository.save(bonus);
        UserResponse userResponse = userMapper.toResponse(user);
        String token = jwtUtil.generateToken(user.getEmail(), user.getId(), user.getRole().name());
        return AuthResponse.builder()
                .token(token)
                .user(userResponse)
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_CREDENTIALS));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }
        UserResponse userResponse = userMapper.toResponse(user);
        String token = jwtUtil.generateToken(user.getEmail(), user.getId(), user.getRole().name());
        return AuthResponse.builder()
                .token(token)
                .user(userResponse)
                .build();
    }

    public UserResponse me(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return userMapper.toResponse(user);
    }
}
