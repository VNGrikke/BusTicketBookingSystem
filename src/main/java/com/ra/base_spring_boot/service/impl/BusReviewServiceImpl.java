package com.ra.base_spring_boot.service.impl;

import com.ra.base_spring_boot.dto.req.CreateReviewRequest;
import com.ra.base_spring_boot.dto.req.UpdateReviewRequest;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;
import com.ra.base_spring_boot.dto.resp.ReviewResponse;
import com.ra.base_spring_boot.dto.resp.page.PaginationDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpForbiden;
import com.ra.base_spring_boot.model.entity.Account;
import com.ra.base_spring_boot.model.entity.Bus;
import com.ra.base_spring_boot.model.entity.BusReview;
import com.ra.base_spring_boot.repository.AccountRepo;
import com.ra.base_spring_boot.repository.BusRepository;
import com.ra.base_spring_boot.repository.BusReviewRepo;
import com.ra.base_spring_boot.security.principle.AccountPrincipal;
import com.ra.base_spring_boot.service.BusReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BusReviewServiceImpl implements BusReviewService {

    private final BusReviewRepo reviewRepo;
    private final BusRepository busRepo;
    private final AccountRepo accountRepo;

    @Override
    public ApiResponse<PaginationResponse<ReviewResponse>> getReviewsByBus(Integer busId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createdAt").descending());
        Page<BusReview> reviewPage = reviewRepo.findByBus_Id(busId, pageable);

        List<ReviewResponse> items = reviewPage.getContent().stream()
                .map(this::toDto)
                .toList();

        PaginationResponse<ReviewResponse> paginationData = new PaginationResponse<>();
        paginationData.setItems(items);
        paginationData.setPagination(PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(reviewPage.getTotalPages())
                .totalItems(reviewPage.getTotalElements())
                .build()
        );

        return ApiResponse.success(paginationData, "Lấy danh sách đánh giá thành công");
    }

    @Override
    public ApiResponse<ReviewResponse> createReview(CreateReviewRequest request, AccountPrincipal principal) {
        Bus bus = busRepo.findById(request.getBusId())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy xe buýt"));

        Account account = accountRepo.findById(principal.getId())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy người dùng"));

        if (reviewRepo.findByBus_IdAndAccount_Id(bus.getId(), account.getId()).isPresent()) {
            throw new HttpBadRequest("Bạn đã đánh giá xe buýt này rồi");
        }

        BusReview review = new BusReview();
        review.setBus(bus);
        review.setAccount(account);
        review.setRating(request.getRating());
        review.setReview(request.getReview());

        return ApiResponse.success(toDto(reviewRepo.save(review)), "Đánh giá thành công");
    }

    @Override
    public ApiResponse<ReviewResponse> updateReview(Integer reviewId, UpdateReviewRequest request, AccountPrincipal principal) {
        BusReview review = reviewRepo.findById(reviewId)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy đánh giá"));

        if (!review.getAccount().getId().equals(principal.getId())) {
            throw new HttpForbiden("Không thể sửa đánh giá của người khác");
        }

        review.setRating(request.getRating());
        review.setReview(request.getReview());

        return ApiResponse.success(toDto(reviewRepo.save(review)), "Cập nhật đánh giá thành công");
    }

    @Override
    public ApiResponse<?> deleteReview(Integer reviewId, AccountPrincipal principal) {
        BusReview review = reviewRepo.findById(reviewId)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy đánh giá"));

        Integer userId = principal.getId();
        boolean isOwner = review.getAccount().getId().equals(userId);
        boolean isAdmin = principal.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (!isOwner && !isAdmin) {
            throw new HttpForbiden("Không thể xóa đánh giá của người khác");
        }

        reviewRepo.delete(review);
        return ApiResponse.success(null, "Xoá đánh giá thành công");
    }

    private ReviewResponse toDto(BusReview review) {
        ReviewResponse dto = new ReviewResponse();
        dto.setId(review.getId());
        dto.setRating(review.getRating());
        dto.setReview(review.getReview());
        dto.setReviewerName(review.getAccount().getFirstName() + " " + review.getAccount().getLastName());
        dto.setCreatedAt(review.getCreatedAt());
        return dto;
    }
}
