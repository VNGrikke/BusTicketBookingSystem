package com.ra.base_spring_boot.dto.request.paymentProvider;

import com.ra.base_spring_boot.model.enums.PaymentProviderStatus;
import com.ra.base_spring_boot.model.enums.ProviderType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentProviderRequestDTO {
    @NotBlank
    private String providerName;

    @NotNull
    private String  providerType;

    @NotBlank
    private String apiEndpoint;

    @NotNull
    private PaymentProviderStatus status;
}

