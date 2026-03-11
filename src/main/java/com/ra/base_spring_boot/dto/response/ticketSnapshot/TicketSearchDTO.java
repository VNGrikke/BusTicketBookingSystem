package com.ra.base_spring_boot.dto.response.ticketSnapshot;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TicketSearchDTO {
    private Integer ticketId;
    private String departureStation;
    private String arrivalStation;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private Double price;
}
