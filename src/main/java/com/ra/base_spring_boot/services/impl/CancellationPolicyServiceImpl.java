package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.policy.CreateCancellationPolicyRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.policy.CancellationPolicyDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.CancellationPolicy;
import com.ra.base_spring_boot.model.entity.PolicyAssignment;
import com.ra.base_spring_boot.model.enums.CancellationPolicyStatus;
import com.ra.base_spring_boot.model.enums.PolicyScope;
import com.ra.base_spring_boot.repository.policy.CancellationPolicyRepo;
import com.ra.base_spring_boot.services.CancellationPolicyService;
import com.ra.base_spring_boot.validate.ValidDisplayList;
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

import java.util.List;
import java.util.NoSuchElementException;

@RequiredArgsConstructor
@Service
public class CancellationPolicyServiceImpl implements CancellationPolicyService {
    private final CancellationPolicyRepo policyRepo;
    private final ValidDisplayList validDisplayList;

    @Transactional
    public ApiResponse<CancellationPolicyDTO> createPolicy(CreateCancellationPolicyRequest req) {
        String name = req.getName().trim();

        validatePolicy(req);

        CancellationPolicy p = new CancellationPolicy();
        p.setName(name);
        p.setDescriptions(req.getDescriptions());
        p.setCancelTimeLimitMinutes(req.getCancelTimeLimitMinutes());
        p.setRefundPercentage(req.getRefundPercentage());
        p.setStatus( CancellationPolicyStatus.ENABLED);
        p.setValidFrom(req.getValidFrom());
        p.setValidTo(req.getValidTo());

        try {
            var saved = policyRepo.saveAndFlush(p);
            return ApiResponse.success(mapToDTO(saved), "Policy created successfully");
        } catch (DataIntegrityViolationException e) {
            throw new HttpBadRequest("Policy name already exists");
        }
    }

    @Override
    public ApiResponse<Void> deletePolicy(Integer id) {
        CancellationPolicy c = policyRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Cancellation Policy not found"));
        c.setStatus(CancellationPolicyStatus.DISABLED);
        policyRepo.save(c);
        return ApiResponse.success(null, "Policy deleted successfully");
    }

    @Override
    public ApiResponse<PaginationResponse<CancellationPolicyDTO>> listPolicies(
            int page, int size, String sort, String keyword, CancellationPolicyStatus status
    ) {
        validDisplayList.validPage(page, size, (int) policyRepo.count());

        String sortDir = (sort == null || sort.isBlank()) ? "asc" : sort.trim().toLowerCase();
        validDisplayList.validSort(sortDir);

        Sort sortSpec = sortDir.equals("desc")
                ? Sort.by("createdAt").descending()
                : Sort.by("createdAt").ascending();

        Pageable pageable = PageRequest.of(page, size, sortSpec);

        // non-admin chỉ thấy ENABLED
        if (!isAdmin()) {
            status = CancellationPolicyStatus.ENABLED;
        }

        Page<CancellationPolicy> pageData;
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        String kw = hasKeyword ? keyword.trim() : null;

        if (hasKeyword && status != null) {
            pageData = policyRepo.searchByKeywordAndStatus(kw, status, pageable);
        } else if (hasKeyword) {
            pageData = policyRepo.searchByKeyword(kw, pageable);
        } else if (status != null) {
            pageData = policyRepo.findByStatus(status, pageable);
        } else {
            pageData = policyRepo.findAll(pageable);
        }

        List<CancellationPolicyDTO> items = pageData.getContent()
                .stream()
                .map(this::mapToDTO)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(pageData.getTotalPages() == 0 ? 1 : pageData.getTotalPages())
                .totalItems(pageData.getTotalElements())
                .build();

        PaginationResponse<CancellationPolicyDTO> result = PaginationResponse.<CancellationPolicyDTO>builder()
                .items(items)
                .pagination(pagination)
                .build();

        return ApiResponse.success(result, "Cancellation policy list");
    }


    //helper -------------------------------------------------

    private CancellationPolicyDTO mapToDTO(CancellationPolicy p) {
        return CancellationPolicyDTO.builder()
                .id(p.getId())
                .name(p.getName())
                .descriptions(p.getDescriptions())
                .cancelTimeLimitMinutes(p.getCancelTimeLimitMinutes())
                .refundPercentage(p.getRefundPercentage())
                .status(p.getStatus())
                .validFrom(p.getValidFrom())
                .validTo(p.getValidTo())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }

    private void validatePolicy (CreateCancellationPolicyRequest req){
        String name = req.getName().trim();
        if (policyRepo.existsByName(name)) {
            throw new HttpBadRequest("Policy name already exists");
        }
        if (req.getRefundPercentage() < 0 || req.getRefundPercentage() > 100) {
            throw new HttpBadRequest("Refund percentage must be 0..100");
        }
        if (req.getCancelTimeLimitMinutes() == null || req.getCancelTimeLimitMinutes() <= 0) {
            throw new HttpBadRequest("Cancellation time limit must be > 0 minutes");
        }
        if (req.getValidTo() != null && req.getValidFrom() != null
                && req.getValidTo().isBefore(req.getValidFrom())) {
            throw new HttpBadRequest("validTo must be after validFrom");
        }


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
