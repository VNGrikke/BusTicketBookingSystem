package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.review.CreateBusReviewRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.review.BusReviewResponseDTO;
import com.ra.base_spring_boot.dto.response.reviewResponse.ReviewResponse;
import com.ra.base_spring_boot.model.enums.BusReviewStatus;

public interface BusReviewService {
    ApiResponse<PaginationResponse<BusReviewResponseDTO>> listReviews(
            Integer busId,
            int page,
            int size,
            String sort,
            Integer rating
    );

    ApiResponse<BusReviewResponseDTO> createReview(Integer busId, CreateBusReviewRequest req);

    ApiResponse<Void> deleteReview(Integer busId, Integer reviewId);
}
