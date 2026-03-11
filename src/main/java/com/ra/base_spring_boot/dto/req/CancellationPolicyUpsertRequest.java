package com.ra.base_spring_boot.dto.req;

import lombok.Data;

@Data
public class CancellationPolicyUpsertRequest {
    private Integer routeId;
    private String descriptions;
    private Integer cancellationTimeLimit;
    private Integer refundPercentage;
}
