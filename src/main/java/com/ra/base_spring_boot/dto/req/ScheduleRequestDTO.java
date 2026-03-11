package com.ra.base_spring_boot.dto.req;


import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ScheduleRequestDTO {
    @NotNull(message = "Route ID is required")
    private Integer routeId;

    @NotNull(message = "Bus ID is required")
    private Integer busId;

    @NotNull(message = "Departure time is required")
    @Future(message = "Departure time must be in the future")
    private LocalDateTime departureTime;

    @NotNull(message = "Arrival time is required")
    @Future(message = "Arrival time must be in the future")
    private LocalDateTime arrivalTime;

    @NotNull
    @Min(value = 1, message = "Available seat must be at least 1")
    private Integer availableSeat;

    @NotNull
    @Min(value = 1, message = "Total seats must be at least 1")
    private Integer totalSeats;

    @NotNull
    private String status; // AVAILABLE, FULL, CANCELLED
}