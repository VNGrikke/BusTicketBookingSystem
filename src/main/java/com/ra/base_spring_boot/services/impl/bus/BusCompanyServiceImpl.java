package com.ra.base_spring_boot.services.impl.bus;

import com.ra.base_spring_boot.dto.request.company.CreateBusCompanyRequest;
import com.ra.base_spring_boot.dto.request.company.UpdateBusCompanyRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.bus.BusCompanyResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.BusCompany;
import com.ra.base_spring_boot.model.enums.BusCompanyStatus;
import com.ra.base_spring_boot.repository.bus.BusCompanyRepo;
import com.ra.base_spring_boot.services.BusCompanyService;
import com.ra.base_spring_boot.validate.ValidDisplayList;
import com.ra.base_spring_boot.validate.ValidImage;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BusCompanyServiceImpl implements BusCompanyService {
    private final BusCompanyRepo busCompanyRepo;
    private final ValidImage validImage;
    private final ValidDisplayList validDisplayList;

    @Override
    public ApiResponse<BusCompanyResponseDTO> createBusCompany(CreateBusCompanyRequest req) {
        if(busCompanyRepo.existsByCompanyName(req.getCompanyName())) throw new HttpBadRequest("Company name already exists!");

        BusCompany busCompany = buildBusCompany(req);
        BusCompany saved = busCompanyRepo.save(busCompany);

        return ApiResponse.success(mapToResp(saved),"Create station successfully");
    }

    @Transactional
    @Override
    public ApiResponse<BusCompanyResponseDTO> updateBusCompany(Integer id, UpdateBusCompanyRequest req) {
        BusCompany entity = busCompanyRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Bus company not found"));

        if (req.getCompanyName() != null && !req.getCompanyName().isBlank()) {
            String newName = req.getCompanyName().trim();
            if (busCompanyRepo.existsByCompanyNameAndIdNot(newName, id)) throw new HttpBadRequest("Company name already exists!");
            entity.setCompanyName(newName);
        }

        if (req.getDescriptions() != null) {
            entity.setDescriptions(req.getDescriptions());
        }

        if (req.getImage() != null && !req.getImage().isEmpty()) {
            String allowedFiles = "image/jpeg,image/png,image/jpg";
            long allowedSize = 2L * 1024 * 1024;
            String url = validImage.validAndUploadImage(req.getImage(), allowedSize, allowedFiles);
            entity.setImage(url);
        }

        entity.setUpdatedAt(LocalDateTime.now());
        BusCompany saved = busCompanyRepo.save(entity);

        return ApiResponse.success(mapToResp(saved), "Bus company updated successfully");
    }

    @Override
    public ApiResponse<PaginationResponse<BusCompanyResponseDTO>> listBusCompanies(
            int page, int size, String sort, String keyword, BusCompanyStatus status
    ) {
        validDisplayList.validPage(page, size, (int) busCompanyRepo.count());

        String sortDir = (sort == null || sort.isBlank()) ? "asc" : sort.trim().toLowerCase();
        validDisplayList.validSort(sortDir);

        Sort sortSpec = sortDir.equals("desc")
                ? Sort.by("createdAt").descending()
                : Sort.by("createdAt").ascending();

        Pageable pageable = PageRequest.of(page, size, sortSpec);

        if (!isAdmin()) {
            status = BusCompanyStatus.ENABLED;
        }

        Page<BusCompany> companyPage;
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        String kw = hasKeyword ? keyword.trim() : null;

        if (hasKeyword && status != null) {
            companyPage = busCompanyRepo
                    .findByCompanyNameContainingIgnoreCaseAndStatus(kw, status, pageable);
        } else if (hasKeyword) {
            companyPage = busCompanyRepo
                    .findByCompanyNameContainingIgnoreCase(kw, pageable);
        } else if (status != null) {
            companyPage = busCompanyRepo.findByStatus(status, pageable);
        } else {
            companyPage = busCompanyRepo.findAll(pageable);
        }

        List<BusCompanyResponseDTO> items = companyPage.getContent()
                .stream()
                .map(this::mapToResp)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(companyPage.getTotalPages() == 0 ? 1 : companyPage.getTotalPages())
                .totalItems(companyPage.getTotalElements())
                .build();

        PaginationResponse<BusCompanyResponseDTO> result = PaginationResponse.<BusCompanyResponseDTO>builder()
                .items(items)
                .pagination(pagination)
                .build();

        return ApiResponse.success(result, "Bus company list");
    }


    @Override
    public ApiResponse<BusCompanyResponseDTO> getBusCompanyById(Integer id) {
        BusCompany c = busCompanyRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Bus company not found"));

        if (!isAdmin() && c.getStatus() != BusCompanyStatus.ENABLED) {
            throw new NoSuchElementException("Bus company not found");
        }

        return ApiResponse.success(mapToResp(c), "Bus company detail");
    }

    @Override
    public ApiResponse<Void> deleteBusCompany(Integer id) {
        BusCompany c = busCompanyRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Bus company not found"));
        c.setStatus(BusCompanyStatus.DISABLED);
        busCompanyRepo.save(c);
        return ApiResponse.success(null,"Bus company delete successfully");
    }


    // helper ---------------------------------------------------------------
    private BusCompany buildBusCompany (CreateBusCompanyRequest request){
        String allowedFiles = "image/jpeg,image/png,image/jpg";
        long allowedSize = 2L * 1024 * 1024;
        String url = validImage.validAndUploadImage(request.getImage(),allowedSize , allowedFiles);

        return BusCompany.builder()
                .companyName(request.getCompanyName())
                .image(url)
                .descriptions(request.getDescriptions())
                .status(BusCompanyStatus.ENABLED)
                .build();
    }

    private BusCompanyResponseDTO mapToResp(BusCompany entity) {
        return BusCompanyResponseDTO.builder()
                .id(entity.getId())
                .companyName(entity.getCompanyName())
                .image(entity.getImage())
                .descriptions(entity.getDescriptions())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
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
