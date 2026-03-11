package com.ra.base_spring_boot.dto.request.ticket.cancel;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class EffectivePolicy {
    private boolean enabled;
    private int cutoffMinutes;
    private double refundPercent; // 0..100
}

