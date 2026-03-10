package com.predictionmarket.controller;

import com.predictionmarket.model.dto.request.BetRequest;
import com.predictionmarket.model.dto.response.BetResponse;
import com.predictionmarket.service.BetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bets")
@RequiredArgsConstructor
public class BetController {

    private final BetService betService;

    @PostMapping
    public ResponseEntity<BetResponse> placeBet(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody BetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(betService.placeBet(userId, request));
    }

    @GetMapping("/my")
    public ResponseEntity<Page<BetResponse>> getMyBets(
            @AuthenticationPrincipal Long userId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(betService.getMyBets(userId, pageable));
    }

    @GetMapping("/market/{marketId}")
    public ResponseEntity<List<BetResponse>> getBetsByMarket(
            @PathVariable Long marketId,
            @AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(betService.getBetsByMarket(marketId, userId));
    }
}
