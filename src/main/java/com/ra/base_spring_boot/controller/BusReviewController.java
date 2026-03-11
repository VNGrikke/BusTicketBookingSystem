package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.req.CreateReviewRequest;
import com.ra.base_spring_boot.dto.req.UpdateReviewRequest;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;
import com.ra.base_spring_boot.dto.resp.ReviewResponse;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.service.BusReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bus-review")
@RequiredArgsConstructor
public class BusReviewController {

    private final BusReviewService reviewService;

    @GetMapping("/bus/{busId}")
    public ResponseEntity<ApiResponse<PaginationResponse<ReviewResponse>>> getByBus(
            @PathVariable Integer busId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reviewService.getReviewsByBus(busId, page, size));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            @RequestBody @Valid CreateReviewRequest request,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body( reviewService.createReview(request, principal));
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @PathVariable Integer reviewId,
            @RequestBody @Valid UpdateReviewRequest request,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(reviewService.updateReview(reviewId, request, principal));
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<ApiResponse<?>> deleteReview(
            @PathVariable Integer reviewId,
            @AuthenticationPrincipal AccountPrincipal principal) {
        return ResponseEntity.ok(reviewService.deleteReview(reviewId, principal));
    }
}
