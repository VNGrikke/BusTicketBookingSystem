package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.cloudinary.CloudinaryService;
import com.ra.base_spring_boot.dto.request.station.CreateStationRequest;
import com.ra.base_spring_boot.dto.request.station.UpdateStationRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.bus.BusCompanyResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.station.StationResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.BusCompany;
import com.ra.base_spring_boot.model.entity.Station;
import com.ra.base_spring_boot.model.enums.BusCompanyStatus;
import com.ra.base_spring_boot.model.enums.StationStatus;
import com.ra.base_spring_boot.repository.station.StationRepo;
import com.ra.base_spring_boot.services.StationService;
import com.ra.base_spring_boot.validate.ValidDisplayList;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class StationServiceImpl implements StationService {
    private final CloudinaryService cloudinaryService;
    private final StationRepo stationRepo;
    private final ValidDisplayList validDisplayList;

    @Override
    public ApiResponse<StationResponseDTO> createStation(CreateStationRequest stationDto) {
        if (stationRepo.existsByName(stationDto.getName())) {
            throw new HttpBadRequest("The bus station name already exists !");
        }

        String imgURL = uploadImage(stationDto.getFile());
        String wallpaperURL = uploadImage(stationDto.getWallPaperFile());

        Station station = Station.builder()
                .name(stationDto.getName())
                .image(imgURL)
                .wallpaper(wallpaperURL)
                .descriptions(stationDto.getDescriptions())
                .location(stationDto.getLocation())
                .status(StationStatus.ENABLED)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Station saved = stationRepo.save(station);

        StationResponseDTO dto = mapToDto(saved);

        return ApiResponse.success(
                dto,
                "Create station successfully"
        );
    }


    @Transactional
    @Override
    public ApiResponse<StationResponseDTO> updateStation(Integer id, UpdateStationRequest dto) {
        Station station = stationRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Station not found"));

        if (stationRepo.existsByNameAndIdNot(dto.getName(), id)) {
            throw new HttpBadRequest("The bus station name already exists!");
        }

        // Upload nếu có file mới; không có thì giữ nguyên
        String newImg = null, newWallpaper = null;
        if (dto.getFile() != null && !dto.getFile().isEmpty()) {
            newImg = uploadImage(dto.getFile());
        }
        if (dto.getWallPaperFile() != null && !dto.getWallPaperFile().isEmpty()) {
            newWallpaper = uploadImage(dto.getWallPaperFile());
        }

        station.setName(dto.getName());
        station.setDescriptions(dto.getDescriptions());
        station.setLocation(dto.getLocation());
        if (newImg != null) station.setImage(newImg);
        if (newWallpaper != null) station.setWallpaper(newWallpaper);
        station.setUpdatedAt(LocalDateTime.now());

        Station saved = stationRepo.save(station);
        return ApiResponse.success(mapToDto(saved), "Update station successfully");
    }


    @Override
    public ApiResponse<PaginationResponse<StationResponseDTO>> listStations(
            int page,
            int size,
            String sort,
            String keyword,
            StationStatus status
    ) {
        validDisplayList.validPage(page, size, (int) stationRepo.count());

        // --- normalize sort ---
        String sortDir = (sort == null || sort.isBlank()) ? "asc" : sort.trim().toLowerCase();
        validDisplayList.validSort(sortDir);

        Sort sortSpec = sortDir.equals("desc")
                ? Sort.by("createdAt").descending()
                : Sort.by("createdAt").ascending();

        Pageable pageable = PageRequest.of(page, size, sortSpec);

        if (!isAdmin()) {
            status = StationStatus.ENABLED;
        }

        Page<Station> stationPage;
        if (keyword != null && !keyword.isBlank() && status != null) {
            stationPage = stationRepo.findByNameContainingIgnoreCaseAndStatus(keyword.trim(), status, pageable);
        } else if (keyword != null && !keyword.isBlank()) {
            stationPage = stationRepo.findByNameContainingIgnoreCase(keyword.trim(), pageable);
        } else if (status != null) {
            stationPage = stationRepo.findByStatus(status, pageable);
        } else {
            stationPage = stationRepo.findAll(pageable);
        }

        List<StationResponseDTO> stationDTOs = stationPage.getContent()
                .stream()
                .map(this::mapToDto)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(stationPage.getTotalPages() == 0 ? 1 : stationPage.getTotalPages())
                .totalItems(stationPage.getTotalElements())
                .build();

        PaginationResponse<StationResponseDTO> result = PaginationResponse.<StationResponseDTO>builder()
                .items(stationDTOs)
                .pagination(pagination)
                .build();

        return ApiResponse.success(result, "Station list");
    }

    @Override
    public ApiResponse<StationResponseDTO> getStationById(Integer id) {
        Station s = stationRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Station not found"));

        if (!isAdmin() && s.getStatus() != StationStatus.ENABLED) {
            throw new NoSuchElementException("Station not found");
        }

        return ApiResponse.success(mapToDto(s), "Station detail");
    }

    @Override
    public ApiResponse<Void> deleteStationById(Integer id) {
        Station s = stationRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Station not found"));
        s.setStatus(StationStatus.DISABLED);
        stationRepo.save(s);
        return ApiResponse.success(null,"Delete station successfully");
    }


    // helper--------------------
    private String uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new HttpBadRequest("File cannot be empty!");

        long maxSize = 2 * 1024 * 1024; // 2MB
        if (file.getSize() > maxSize) throw new HttpBadRequest("File size must not exceed 2MB!");


        // Validate định dạng
        String contentType = file.getContentType();
        if (contentType == null ||
                !(contentType.equalsIgnoreCase("image/jpeg") ||
                        contentType.equalsIgnoreCase("image/png") ||
                        contentType.equalsIgnoreCase("image/jpg"))) {
            throw new HttpBadRequest("Invalid file type! Only JPG and PNG are allowed.");
        }

        try {
            return cloudinaryService.uploadFile(file);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    private StationResponseDTO mapToDto(Station station) {
        return StationResponseDTO.builder()
                .name(station.getName())
                .image(station.getImage())
                .wallpaper(station.getWallpaper())
                .descriptions(station.getDescriptions())
                .location(station.getLocation())
                .status(station.getStatus())
                .createdAt(station.getCreatedAt())
                .updatedAt(station.getUpdatedAt())
                .build();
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
