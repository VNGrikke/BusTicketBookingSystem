package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.req.BannerRequestDTO;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.BannerResponseDTO;
import com.ra.base_spring_boot.dto.resp.page.PaginationDTO;
import com.ra.base_spring_boot.service.BannerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

@RestController
@RequestMapping("/api/v1/banners")
@CrossOrigin("*")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    @GetMapping
    public ResponseEntity<ApiResponse<PaginationDTO>> getAllBanners(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "") String keyword) {

        try {
            PaginationDTO paginationDTO = bannerService.getAllBanners(page, size, sortBy, sortDir, keyword);
            return ResponseEntity.ok(ApiResponse.success(paginationDTO, "Get banners successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.fail("Failed to get banners", Collections.singletonList(e.getMessage())));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BannerResponseDTO>> createBanner(
            @Valid @ModelAttribute BannerRequestDTO bannerRequestDTO) {
        try {
            BannerResponseDTO createdBanner = bannerService.createBanner(bannerRequestDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(createdBanner, "Banner created successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.fail("Failed to create banner", Collections.singletonList(e.getMessage())));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<BannerResponseDTO>> updateBannerStatus(
            @PathVariable Integer id,
            @RequestParam Boolean status) {
        try {
            BannerResponseDTO updatedBanner = bannerService.updateBannerStatus(id, status);
            return ResponseEntity.ok(ApiResponse.success(updatedBanner, "Banner status updated successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.fail("Banner not found", Collections.singletonList(e.getMessage())));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.fail("Failed to update banner status", Collections.singletonList(e.getMessage())));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBanner(@PathVariable Integer id) {
        try {
            bannerService.deleteBanner(id);
            return ResponseEntity.ok(ApiResponse.success(null, "Banner deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.fail("Banner not found", Collections.singletonList(e.getMessage())));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.fail("Failed to delete banner", Collections.singletonList(e.getMessage())));
        }
    }
}