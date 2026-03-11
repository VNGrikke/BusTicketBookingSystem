package com.ra.base_spring_boot.dto.response.ticket.cancel;

import com.ra.base_spring_boot.model.enums.TicketStatus;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class CancelledTicketDTO {
    private Integer ticketId;
    private Double price;
    private Double refundAmount;
    private TicketStatus status;
}