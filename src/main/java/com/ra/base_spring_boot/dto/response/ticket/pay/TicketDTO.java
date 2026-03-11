package com.ra.base_spring_boot.dto.response.ticket.pay;

import com.ra.base_spring_boot.model.enums.TicketStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class TicketDTO {
    private Integer ticketId;
    private Integer scheduleId;
    private Integer seatId;
    private String  seatNumber;
    private Double  price;
    private TicketStatus status;     // PAID
}