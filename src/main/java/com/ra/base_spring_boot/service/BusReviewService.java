package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.req.CreateReviewRequest;
import com.ra.base_spring_boot.dto.req.UpdateReviewRequest;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;
import com.ra.base_spring_boot.dto.resp.ReviewResponse;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;

public interface BusReviewService {
    ApiResponse<PaginationResponse<ReviewResponse>> getReviewsByBus(Integer busId, int page, int size);
    ApiResponse<ReviewResponse> createReview(CreateReviewRequest request, AccountPrincipal principal);
    ApiResponse<ReviewResponse> updateReview(Integer reviewId, UpdateReviewRequest request, AccountPrincipal principal);
    ApiResponse<?> deleteReview(Integer reviewId, AccountPrincipal principal);
}
