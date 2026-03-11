package com.ra.base_spring_boot.dto.request.schedule;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class CreateScheduleRequest {
    @NotNull(message = "Route ID must not be null")
    private Integer routeId;

    @NotNull(message = "Bus ID must not be null")
    private Integer busId;

    @NotNull(message = "Departure time must not be null")
    @Future(message = "Departure time must be in the future")
    private LocalDateTime departureTime;
}