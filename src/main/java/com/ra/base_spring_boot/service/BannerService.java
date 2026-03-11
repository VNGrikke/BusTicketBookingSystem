package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.req.BannerRequestDTO;
import com.ra.base_spring_boot.dto.resp.BannerResponseDTO;
import com.ra.base_spring_boot.dto.resp.page.PaginationDTO;

public interface BannerService {
    PaginationDTO getAllBanners(int page, int size, String sortBy, String sortDir, String keyword);
    BannerResponseDTO createBanner(BannerRequestDTO bannerRequestDTO);
    BannerResponseDTO updateBannerStatus(Integer id, Boolean status);
    void deleteBanner(Integer id);
}