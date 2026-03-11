package com.ra.base_spring_boot.dto.response.policy;

import com.ra.base_spring_boot.model.enums.CancellationPolicyStatus;
import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CancellationPolicyDTO {
    private Integer id;
    private String name;
    private String descriptions;
    private Integer cancelTimeLimitMinutes;   // thời gian hủy cho phép (phút)
    private Integer refundPercentage;         // % hoàn tiền (0..100)
    private CancellationPolicyStatus status;  // ENABLED / DISABLED
    private LocalDateTime validFrom;          // thời điểm bắt đầu hiệu lực (có thể null)
    private LocalDateTime validTo;            // thời điểm kết thúc hiệu lực (có thể null)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
