package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.banner.CreateBannerRequest;
import com.ra.base_spring_boot.dto.request.banner.UpdateBannerRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.banner.BannerResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.Banner;
import com.ra.base_spring_boot.model.enums.BannerStatus;
import com.ra.base_spring_boot.repository.banner.BannerRepo;
import com.ra.base_spring_boot.services.BannerService;
import com.ra.base_spring_boot.validate.ValidDisplayList;
import com.ra.base_spring_boot.validate.ValidImage;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {
    private final ValidImage validImage;
    private final BannerRepo bannerRepo;
    private final ValidDisplayList validDisplayList;

    @Override
    public ApiResponse<BannerResponseDTO> createBanner(CreateBannerRequest request) {
        if(bannerRepo.existsByPosition(request.getPosition())) throw new HttpBadRequest("Position in app already exist!");
        Banner banner = buildBanner(request);
        Banner saved = bannerRepo.save(banner);
        return ApiResponse.success(mapToResponse(saved),"Create station successfully");

    }


    @Transactional
    @Override
    public ApiResponse<BannerResponseDTO> updateBanner(Integer id, UpdateBannerRequest req) {
        Banner entity = bannerRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Banner not found"));

        if (req.getPosition() != null && !req.getPosition().isBlank()) {
            String newPos = req.getPosition().trim();
            if (bannerRepo.existsByPositionAndIdNot(newPos, id)) {
                throw new HttpBadRequest("Position in app already exist!");
            }
            entity.setPosition(newPos);
        }

        if (req.getImage() != null && !req.getImage().isEmpty()) {
            String allowedFiles = "image/jpeg,image/png,image/jpg";
            long allowedSize = 2L * 1024 * 1024; // 2MB
            String url = validImage.validAndUploadImage(req.getImage(), allowedSize, allowedFiles);
            entity.setBannerUrl(url);
        }

        entity.setUpdatedAt(LocalDateTime.now());

        Banner saved = bannerRepo.save(entity);
        return ApiResponse.success(mapToResponse(saved), "Banner updated successfully");
    }


    @Transactional
    @Override
    public ApiResponse<Void> deleteBanner(Integer id) {
        Banner banner = bannerRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Banner not found"));
        bannerRepo.delete(banner);
        return ApiResponse.success(null, "Banner deleted successfully");
    }


    @Override
    public ApiResponse<PaginationResponse<BannerResponseDTO>> listBanners(
            int page, int size, String sort, String keyword, BannerStatus status
    ) {
        validDisplayList.validPage(page, size, (int) bannerRepo.count());

        String sortDir = (sort == null || sort.isBlank()) ? "asc" : sort.trim().toLowerCase();
        validDisplayList.validSort(sortDir);

        Sort sortSpec = sortDir.equals("desc")
                ? Sort.by("createdAt").descending()
                : Sort.by("createdAt").ascending();

        Pageable pageable = PageRequest.of(page, size, sortSpec);

        if (!isAdmin()) {
            status = BannerStatus.ENABLED;
        }

        Page<Banner> pageData;
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        String kw = hasKeyword ? keyword.trim() : null;

        if (hasKeyword && status != null) {
            pageData = bannerRepo.findByPositionContainingIgnoreCaseAndStatus(kw, status, pageable);
        } else if (hasKeyword) {
            pageData = bannerRepo.findByPositionContainingIgnoreCase(kw, pageable);
        } else if (status != null) {
            pageData = bannerRepo.findByStatus(status, pageable);
        } else {
            pageData = bannerRepo.findAll(pageable);
        }

        List<BannerResponseDTO> items = pageData.getContent()
                .stream()
                .map(this::mapToResponse)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(pageData.getTotalPages() == 0 ? 1 : pageData.getTotalPages())
                .totalItems(pageData.getTotalElements())
                .build();

        PaginationResponse<BannerResponseDTO> result = PaginationResponse.<BannerResponseDTO>builder()
                .items(items)
                .pagination(pagination)
                .build();

        return ApiResponse.success(result, "Banner list");
    }


    //helper ------------------------
    private Banner buildBanner (CreateBannerRequest request){
        String allowedFiles = "image/jpeg,image/png,image/jpg";
        long allowedSize = 2L * 1024 * 1024;
        String url = validImage.validAndUploadImage(request.getImage(),allowedSize , allowedFiles);

        return Banner.builder()
                .bannerUrl(url)
                .position(request.getPosition())
                .status(BannerStatus.ENABLED)
                .build();
    }

    private BannerResponseDTO mapToResponse (Banner banner){
        BannerResponseDTO dto = new BannerResponseDTO();
        dto.setId(banner.getId());
        dto.setBannerUrl(banner.getBannerUrl());
        dto.setPosition(banner.getPosition());
        dto.setStatus(banner.getStatus());
        dto.setCreatedAt(banner.getCreatedAt());
        dto.setUpdatedAt(banner.getUpdatedAt());
        return dto;
    }

    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        for (GrantedAuthority a : auth.getAuthorities()) {
            String r = a.getAuthority();
            if ("ROLE_ADMIN".equals(r) || "ADMIN".equals(r)) return true;
        }
        return false;
    }
}
