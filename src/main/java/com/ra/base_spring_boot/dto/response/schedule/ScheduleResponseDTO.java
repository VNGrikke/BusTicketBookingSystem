package com.ra.base_spring_boot.dto.response.schedule;

import com.ra.base_spring_boot.model.enums.ScheduleStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ScheduleResponseDTO {
    private Integer id;

    private Integer routeId;
    private Integer departureStationId;
    private String departureStationName;
    private Integer arrivalStationId;
    private String arrivalStationName;

    private Integer busId;
    private String busName;
    private String licensePlate;
    private Integer companyId;
    private String companyName;

    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;

    private Integer duration;  // từ route
    private Integer distance;  // từ route
    private Double routePrice; // giá niêm yết tuyến

    private Integer totalSeats;
    private Integer availableSeat;

    private ScheduleStatus status;

}

