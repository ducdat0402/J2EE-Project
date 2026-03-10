package com.predictionmarket.service;

import com.predictionmarket.exception.AppException;
import com.predictionmarket.exception.ErrorCode;
import com.predictionmarket.mapper.UserMapper;
import com.predictionmarket.model.dto.request.UpdateProfileRequest;
import com.predictionmarket.model.dto.response.UserResponse;
import com.predictionmarket.model.entity.User;
import com.predictionmarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public List<UserResponse> getLeaderboard(Pageable pageable) {
        Page<User> page = userRepository.findAllByOrderByBalanceDesc(
                pageable.getPageSize() > 0 ? pageable : Pageable.ofSize(20).first());
        return page.getContent().stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    public UserResponse getProfile(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse updateMe(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (request.getUsername() != null && !request.getUsername().isBlank()) {
            if (userRepository.existsByUsername(request.getUsername()) && !request.getUsername().equals(user.getUsername())) {
                throw new AppException(ErrorCode.USER_ALREADY_EXISTS, "Username already taken");
            }
            user.setUsername(request.getUsername());
        }
        user = userRepository.save(user);
        return userMapper.toResponse(user);
    }
}
