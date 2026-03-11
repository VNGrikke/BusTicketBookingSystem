package com.ra.base_spring_boot.dto.response.paymentProvider;


import com.ra.base_spring_boot.model.enums.PaymentProviderStatus;
import com.ra.base_spring_boot.model.enums.ProviderType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentProviderResponseDTO {
    private Integer id;
    private String providerName;
    private ProviderType providerType;
    private String apiEndpoint;
    private PaymentProviderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
