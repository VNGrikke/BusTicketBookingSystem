package com.ra.base_spring_boot.service.impl;

import com.ra.base_spring_boot.cloudinary.CloudinaryService;
import com.ra.base_spring_boot.dto.req.BannerRequestDTO;
import com.ra.base_spring_boot.dto.resp.BannerResponseDTO;
import com.ra.base_spring_boot.dto.resp.page.PaginationDTO;
import com.ra.base_spring_boot.model.entity.Banner;
import com.ra.base_spring_boot.repository.BannerRepository;
import com.ra.base_spring_boot.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BannerServiceImpl implements BannerService {
    @Autowired
    private BannerRepository bannerRepository;

    @Autowired
    private CloudinaryService cloudinaryService;

    @Override
    public PaginationDTO getAllBanners(int page, int size, String sortBy, String sortDir, String keyword) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Banner> bannersPage;
        if (keyword != null && !keyword.trim().isEmpty()) {
            bannersPage = bannerRepository.findByPositionContainingIgnoreCase(keyword, pageable);
        } else {
            bannersPage = bannerRepository.findAll(pageable);
        }

        List<BannerResponseDTO> bannerDTOs = bannersPage.getContent()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return PaginationDTO.builder()
                .currentPage(bannersPage.getNumber())
                .pageSize(bannersPage.getSize())
                .totalPages(bannersPage.getTotalPages())
                .totalItems(bannersPage.getTotalElements())
                .content(bannerDTOs)
                .build();
    }

    @Override
    public BannerResponseDTO createBanner(BannerRequestDTO request) {
        try {
            String imageUrl = cloudinaryService.uploadFile(request.getImage());

            Banner banner = new Banner();
            banner.setBannerUrl(imageUrl);
            banner.setPosition(request.getPosition());

            Banner saved = bannerRepository.save(banner);
            return convertToDTO(saved);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image: " + e.getMessage(), e);
        }
    }

    @Override
    public BannerResponseDTO updateBannerStatus(Integer id, Boolean status) {
        Banner banner = bannerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Banner not found with id: " + id));

        Banner saved = bannerRepository.save(banner);
        return convertToDTO(saved);
    }

    @Override
    public void deleteBanner(Integer id) {
        if (!bannerRepository.existsById(id)) {
            throw new RuntimeException("Banner not found with id: " + id);
        }
        bannerRepository.deleteById(id);
    }

    private BannerResponseDTO convertToDTO(Banner banner) {
        BannerResponseDTO dto = new BannerResponseDTO();
        dto.setId(banner.getId());
        dto.setBannerUrl(banner.getBannerUrl());
        dto.setPosition(banner.getPosition());
        return dto;
    }
}