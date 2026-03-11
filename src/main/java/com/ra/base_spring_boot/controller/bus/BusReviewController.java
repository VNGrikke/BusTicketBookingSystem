package com.ra.base_spring_boot.controller.bus;

import com.ra.base_spring_boot.dto.request.review.CreateBusReviewRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.review.BusReviewResponseDTO;
import com.ra.base_spring_boot.dto.response.reviewResponse.ReviewResponse;
import com.ra.base_spring_boot.model.enums.BusReviewStatus;
import com.ra.base_spring_boot.services.BusReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/buses/reviews")
@RequiredArgsConstructor
@Tag(name = "Bus review")
public class BusReviewController {

    private final BusReviewService busReviewService;

    @Operation(summary = "List bus reviews")
    @GetMapping("/list/{busId}")
    public ApiResponse<PaginationResponse<BusReviewResponseDTO>> list(
            @PathVariable Integer busId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "desc") String sort,
            @RequestParam(required = false) Integer rating
    ) {
        return busReviewService.listReviews(busId, page, size, sort, rating);
    }

    @Operation(summary = "Create a bus review")
    @PostMapping("/create/{busId}")
    public ApiResponse<BusReviewResponseDTO> create(
            @PathVariable Integer busId,
            @RequestBody CreateBusReviewRequest req
    ) {
        return busReviewService.createReview(busId, req);
    }


    @Operation(summary = "Delete my review")
    @DeleteMapping("/delete/{busId}/{reviewId}")
    public ApiResponse<Void> delete(
            @PathVariable Integer busId,
            @PathVariable Integer reviewId
    ) {
        return busReviewService.deleteReview(busId, reviewId);
    }
}
