package com.predictionmarket.controller;

import com.predictionmarket.model.dto.request.StatusCommentRequest;
import com.predictionmarket.model.dto.request.StatusCreateRequest;
import com.predictionmarket.model.dto.response.StatusCommentResponse;
import com.predictionmarket.model.dto.response.StatusResponse;
import com.predictionmarket.model.entity.StatusReaction;
import com.predictionmarket.service.StatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/statuses")
@RequiredArgsConstructor
public class StatusController {

    private final StatusService statusService;

    @PostMapping
    public ResponseEntity<StatusResponse> createStatus(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody StatusCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(statusService.createStatus(userId, request));
    }

    @GetMapping
    public ResponseEntity<Page<StatusResponse>> getFeed(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(statusService.getFeed(userId, page, size));
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<StatusResponse> like(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        return ResponseEntity.ok(statusService.react(userId, id, StatusReaction.ReactionType.LIKE));
    }

    @PostMapping("/{id}/dislike")
    public ResponseEntity<StatusResponse> dislike(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        return ResponseEntity.ok(statusService.react(userId, id, StatusReaction.ReactionType.DISLIKE));
    }

    @DeleteMapping("/{id}/reaction")
    public ResponseEntity<StatusResponse> clearReaction(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        return ResponseEntity.ok(statusService.clearReaction(userId, id));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<StatusCommentResponse> addComment(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @Valid @RequestBody StatusCommentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(statusService.addComment(userId, id, request));
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<List<StatusCommentResponse>> getComments(@PathVariable Long id) {
        return ResponseEntity.ok(statusService.getComments(id));
    }
}

