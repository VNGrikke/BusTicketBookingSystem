package com.ra.base_spring_boot.dto.response.ticket.hold;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class HoldResponseDTO {
    private Integer holdId;
    private Integer scheduleId;
    private Integer seatId;
    private String  seatNumber;
    private double  price;
    private LocalDateTime expiresAt;
}