package com.ra.base_spring_boot.dto.response.ticket.pay;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
public class ReservationDTO {
    private Integer scheduleId;
    private String  routeName;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private LocalDateTime holdsExpireAtMin; // min(expiresAt của các hold)
    private List<ReservedSeatDTO> seats;    // danh sách ghế từ hold
}