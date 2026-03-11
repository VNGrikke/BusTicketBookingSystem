package com.ra.base_spring_boot.dto.response.route;

import com.ra.base_spring_boot.model.enums.RouteStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class RouteResponseDTO {
    private Integer id;
    private String departureStationName;
    private String arrivalStationName;
    private Double price;
    private Integer duration;
    private Integer distance;
    private RouteStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
