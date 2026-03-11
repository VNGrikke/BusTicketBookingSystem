package com.ra.base_spring_boot.dto.request.route;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class CreateRouteRequest {
    @NotNull(message = "Departure station ID is required")
    private Integer departureStationId;

    @NotNull(message = "Arrival station ID is required")
    private Integer arrivalStationId;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private Double price;

    @NotNull(message = "Duration is required")
    @Positive(message = "Duration must be greater than 0")
    private Integer duration;

    @NotNull(message = "Distance is required")
    @Positive(message = "Distance must be greater than 0")
    private Integer distance;
}
