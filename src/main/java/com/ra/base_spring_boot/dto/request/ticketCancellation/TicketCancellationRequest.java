package com.ra.base_spring_boot.dto.request.ticketCancellation;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class TicketCancellationRequest {
    private Integer ticketId;
    private Integer canceledById;
    private String reason;
    private Double refundAmount;
    private LocalDateTime canceledAt;
}
