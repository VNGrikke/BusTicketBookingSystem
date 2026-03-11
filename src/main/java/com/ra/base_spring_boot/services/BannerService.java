package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.banner.CreateBannerRequest;
import com.ra.base_spring_boot.dto.request.banner.UpdateBannerRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.banner.BannerResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.model.enums.BannerStatus;

public interface BannerService {
    ApiResponse<BannerResponseDTO> createBanner (CreateBannerRequest request);
    ApiResponse<BannerResponseDTO> updateBanner(Integer id, UpdateBannerRequest request);
    ApiResponse<Void> deleteBanner(Integer id);

    ApiResponse<PaginationResponse<BannerResponseDTO>> listBanners(
            int page, int size, String sort, String keyword, BannerStatus status
    );
}
