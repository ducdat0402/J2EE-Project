package com.predictionmarket.service;

import com.predictionmarket.exception.AppException;
import com.predictionmarket.exception.ErrorCode;
import com.predictionmarket.model.dto.request.ChatMessageRequest;
import com.predictionmarket.model.dto.response.ChatMessageResponse;
import com.predictionmarket.model.entity.ChatMessage;
import com.predictionmarket.model.entity.User;
import com.predictionmarket.repository.ChatMessageRepository;
import com.predictionmarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getRecent(Long afterId) {
        List<ChatMessage> messages;
        if (afterId != null && afterId > 0) {
            messages = chatMessageRepository.findByIdGreaterThanOrderByIdAsc(afterId);
        } else {
            messages = chatMessageRepository.findRecent(PageRequest.of(0, 50));
            messages.sort(Comparator.comparing(ChatMessage::getId));
        }
        return messages.stream()
                .map(m -> ChatMessageResponse.builder()
                        .id(m.getId())
                        .username(m.getUsername())
                        .content(m.getContent())
                        .createdAt(m.getCreatedAt())
                        .build())
                .toList();
    }

    @Transactional
    public ChatMessageResponse send(Long userId, ChatMessageRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        ChatMessage message = ChatMessage.builder()
                .user(user)
                .username(user.getUsername())
                .content(request.getContent().trim())
                .build();
        ChatMessage saved = chatMessageRepository.save(message);

        return ChatMessageResponse.builder()
                .id(saved.getId())
                .username(saved.getUsername())
                .content(saved.getContent())
                .createdAt(saved.getCreatedAt())
                .build();
    }
}

