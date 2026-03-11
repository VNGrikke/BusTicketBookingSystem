package com.ra.base_spring_boot.services;


import com.ra.base_spring_boot.dto.request.paymentProvider.PaymentProviderRequestDTO;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.paymentProvider.PaymentProviderResponseDTO;
import com.ra.base_spring_boot.model.enums.PaymentProviderStatus;

import java.util.List;

public interface PaymentProviderService {
 ApiResponse<PaginationResponse<PaymentProviderResponseDTO>> listPaymentProviders(
            int page, int size, String sort, String keyword, PaymentProviderStatus status);

    ApiResponse<PaymentProviderResponseDTO> create(PaymentProviderRequestDTO dto);

    ApiResponse<Void> delete(Integer id);
}
