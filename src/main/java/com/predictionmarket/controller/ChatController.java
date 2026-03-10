package com.predictionmarket.controller;

import com.predictionmarket.model.dto.request.ChatMessageRequest;
import com.predictionmarket.model.dto.response.ChatMessageResponse;
import com.predictionmarket.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping
    public ResponseEntity<List<ChatMessageResponse>> getMessages(
            @RequestParam(name = "afterId", required = false) Long afterId
    ) {
        return ResponseEntity.ok(chatService.getRecent(afterId));
    }

    @PostMapping
    public ResponseEntity<ChatMessageResponse> send(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody ChatMessageRequest request
    ) {
        return ResponseEntity.ok(chatService.send(userId, request));
    }
}

