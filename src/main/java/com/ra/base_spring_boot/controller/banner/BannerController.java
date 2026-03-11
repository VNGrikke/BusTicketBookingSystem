package com.ra.base_spring_boot.controller.banner;

import com.ra.base_spring_boot.dto.request.banner.CreateBannerRequest;
import com.ra.base_spring_boot.dto.request.banner.UpdateBannerRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.banner.BannerResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.model.enums.BannerStatus;
import com.ra.base_spring_boot.services.BannerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/banners")
@RequiredArgsConstructor
@Tag(name = "Banner")
public class BannerController {

    private final BannerService bannerService;

    @Operation(summary = "Create new banner (admin)")
    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BannerResponseDTO>> createBanner(
            @RequestPart(value = "position") String position,
            @RequestPart("image") MultipartFile image
    ) {
        CreateBannerRequest req = CreateBannerRequest
                .builder()
                .position(position)
                .image(image)
                .build();

        ApiResponse<BannerResponseDTO> res = bannerService.createBanner(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }


    @Operation(summary = "Update banner (admin)")
    @PutMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BannerResponseDTO>> updateBanner(
            @PathVariable Integer id,
            @RequestPart(value = "position", required = false) String position,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) {
        UpdateBannerRequest req = UpdateBannerRequest.builder()
                .position(position)
                .image(image)
                .build();

        ApiResponse<BannerResponseDTO> res = bannerService.updateBanner(id, req);
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Delete banner (admin)")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBanner(@PathVariable Integer id) {
        ApiResponse<Void> res = bannerService.deleteBanner(id);
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "List banners")
    @GetMapping
    public ApiResponse<PaginationResponse<BannerResponseDTO>> listBanners(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "ENABLED") BannerStatus status
    ) {
        return bannerService.listBanners(page, size, sort, keyword, status);
    }

}