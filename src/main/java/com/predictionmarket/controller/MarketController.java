package com.predictionmarket.controller;

import com.predictionmarket.model.dto.request.MarketRequest;
import com.predictionmarket.model.dto.request.ResolveRequest;
import com.predictionmarket.model.dto.response.MarketResponse;
import com.predictionmarket.model.entity.Market;
import com.predictionmarket.service.MarketService;
import com.predictionmarket.service.PayoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/markets")
@RequiredArgsConstructor
public class MarketController {

    private final MarketService marketService;
    private final PayoutService payoutService;

    @GetMapping
    public ResponseEntity<Page<MarketResponse>> list(
            @RequestParam(required = false) Long category,
            @RequestParam(required = false) Market.Status status,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(marketService.findAll(category, status, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MarketResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(marketService.findById(id));
    }

    @PostMapping
    public ResponseEntity<MarketResponse> create(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody MarketRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(marketService.create(userId, request));
    }

    @PutMapping("/{id}/resolve")
    public ResponseEntity<MarketResponse> resolve(
            @PathVariable Long id,
            @Valid @RequestBody ResolveRequest request) {
        return ResponseEntity.ok(payoutService.resolveMarket(id, request.getWinningOutcomeId()));
    }
}
