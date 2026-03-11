package com.ra.base_spring_boot.dto.request.policy;

import com.ra.base_spring_boot.model.enums.CancellationPolicyStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CreateCancellationPolicyRequest {
    @NotBlank(message = "Name must not be blank")
    private String name;

    private String descriptions;

    @NotNull(message = "Cancel time limit must not be null")
    @Positive(message = "Cancel time limit must be greater than 0")
    private Integer cancelTimeLimitMinutes; // >0

    @NotNull(message = "Refund percentage must not be null")
    @Min(value = 0, message = "Refund percentage must be at least 0")
    @Max(value = 100, message = "Refund percentage must be at most 100")
    private Integer refundPercentage;

    private LocalDateTime validFrom; // optional
    private LocalDateTime validTo;   // optional
}
