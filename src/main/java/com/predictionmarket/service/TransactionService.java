package com.predictionmarket.service;

import com.predictionmarket.exception.AppException;
import com.predictionmarket.exception.ErrorCode;
import com.predictionmarket.mapper.TransactionMapper;
import com.predictionmarket.model.dto.response.TransactionResponse;
import com.predictionmarket.model.entity.User;
import com.predictionmarket.repository.TransactionRepository;
import com.predictionmarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final TransactionMapper transactionMapper;

    public Page<TransactionResponse> getMyTransactions(Long userId, Pageable pageable) {
        if (!userRepository.existsById(userId)) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        return transactionRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(transactionMapper::toResponse);
    }
}
