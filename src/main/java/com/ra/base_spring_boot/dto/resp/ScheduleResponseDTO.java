package com.ra.base_spring_boot.dto.resp;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ScheduleResponseDTO {
    private Integer id;
    private String departureStationName;
    private String arrivalStationName;
    private String busName;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private Integer availableSeat;
    private Integer totalSeats;
    private String status;
}
