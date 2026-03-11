package com.ra.base_spring_boot.dto.response.ticketCancellation;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class TicketCancellationResponse {
    private Integer id;
    private Integer ticketId;
    private Integer canceledById;
    private String reason;
    private Double refundAmount;
    private LocalDateTime canceledAt;
}
