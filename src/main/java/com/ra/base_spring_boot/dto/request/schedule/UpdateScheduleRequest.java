package com.ra.base_spring_boot.dto.request.schedule;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UpdateScheduleRequest {
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private Integer routeId;
    private Integer busId;
    private String reason;
}
