package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.request.paymentProvider.PaymentProviderRequestDTO;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.paymentProvider.PaymentProviderResponseDTO;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.entity.PaymentProvider;
import com.ra.base_spring_boot.model.enums.PaymentProviderStatus;
import com.ra.base_spring_boot.model.enums.ProviderType;
import com.ra.base_spring_boot.repository.paymentProvider.PaymentProviderRepository;
import com.ra.base_spring_boot.services.PaymentProviderService;
import com.ra.base_spring_boot.validate.ValidDisplayList;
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
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentProviderServiceImpl implements PaymentProviderService {
    private final PaymentProviderRepository paymentProviderRepository;
    private final ValidDisplayList validDisplayList;
    private static final List<String> VALID_TYPES = List.of("CARD", "E_WALLET", "BANK_TRANSFER", "QR_CODE");


    @Override
    public ApiResponse<PaginationResponse<PaymentProviderResponseDTO>> listPaymentProviders(
            int page, int size, String sort, String keyword, PaymentProviderStatus status
    ) {
        validDisplayList.validPage(page, size, (int) paymentProviderRepository.count());

        String sortDir = (sort == null || sort.isBlank()) ? "asc" : sort.trim().toLowerCase();
        validDisplayList.validSort(sortDir);

        Sort sortSpec = sortDir.equals("desc")
                ? Sort.by("createdAt").descending()
                : Sort.by("createdAt").ascending();

        Pageable pageable = PageRequest.of(page, size, sortSpec);
        if (!isAdmin()) {
            status = PaymentProviderStatus.ENABLED;
        }

        Page<PaymentProvider> providerPage;
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        String kw = hasKeyword ? keyword.trim() : null;

        if (hasKeyword && status != null) {
            providerPage = paymentProviderRepository.searchByNameAndStatus(kw, status, pageable);
        } else if (hasKeyword) {
            providerPage = paymentProviderRepository.searchByName(kw, pageable);
        } else if (status != null) {
            providerPage = paymentProviderRepository.findByStatus(status, pageable);
        } else {
            providerPage = paymentProviderRepository.findAll(pageable);
        }

        List<PaymentProviderResponseDTO> items = providerPage.getContent()
                .stream()
                .map(this::toResponse)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(providerPage.getTotalPages() == 0 ? 1 : providerPage.getTotalPages())
                .totalItems(providerPage.getTotalElements())
                .build();

        PaginationResponse<PaymentProviderResponseDTO> result =
                PaginationResponse.<PaymentProviderResponseDTO>builder()
                        .items(items)
                        .pagination(pagination)
                        .build();

        return ApiResponse.success(result, "Payment provider list");
    }


    @Override
    @Transactional
    public ApiResponse<PaymentProviderResponseDTO> create(PaymentProviderRequestDTO dto) {
        validateProviderRequest(dto);
        Optional<PaymentProvider> paymentProvider = paymentProviderRepository.findByProviderName(dto.getProviderName());
        if (paymentProvider.isPresent()) {
           if(paymentProvider.get().getStatus().equals(PaymentProviderStatus.DISABLED)) {
               paymentProvider.get().setStatus(PaymentProviderStatus.ENABLED);
           }else{
               throw new HttpBadRequest("The supplier's name is already in the system.");
           }
        }
        PaymentProvider provider = new PaymentProvider();
        provider.setProviderName(dto.getProviderName());
        provider.setProviderType(ProviderType.valueOf(dto.getProviderType().toUpperCase()));

        provider.setApiEndpoint(dto.getApiEndpoint());
        provider.setStatus(dto.getStatus());

        try {
            PaymentProvider saved = paymentProviderRepository.save(provider);
            return ApiResponse.success(toResponse(saved), "Payment Provider created successfully");
        } catch (DataIntegrityViolationException e) {
            throw new HttpBadRequest("PaymentProvider already exists for this direction");
        }
    }

    @Override
    @Transactional
    public ApiResponse<Void> delete(Integer id) {
        PaymentProvider provider = paymentProviderRepository.findById(id)
                .orElseThrow(() -> new HttpBadRequest("The payment provider does not exist."));

        provider.setStatus(PaymentProviderStatus.DISABLED);
        paymentProviderRepository.save(provider);

        return new ApiResponse<>(null, "Payment Provider deleted successfully");
    }

    private void validateProviderRequest(PaymentProviderRequestDTO dto) {
        if (isBlank(dto.getProviderName())) {
            throw new HttpBadRequest("The supplier's name cannot be blank.");
        }
        if (isBlank(dto.getProviderType())) {
            throw new HttpBadRequest("The supplier type cannot be blank.");
        }
        if (isBlank(dto.getApiEndpoint())) {
            throw new HttpBadRequest("The API endpoint cannot be blank.");
        }
        if (!VALID_TYPES.contains(dto.getProviderType().toUpperCase())) {
            throw new HttpBadRequest("Invalid supplier type. Must be one of: " + VALID_TYPES);
        }
        if (dto.getStatus() == null) {
            throw new HttpBadRequest("The status cannot be blank.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }


    private PaymentProviderResponseDTO toResponse(PaymentProvider provider) {
        return PaymentProviderResponseDTO.builder()
                .id(provider.getId())
                .providerName(provider.getProviderName())
                .providerType(provider.getProviderType())
                .apiEndpoint(provider.getApiEndpoint())
                .status(provider.getStatus())
                .createdAt(provider.getCreatedAt())
                .updatedAt(provider.getUpdatedAt())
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


