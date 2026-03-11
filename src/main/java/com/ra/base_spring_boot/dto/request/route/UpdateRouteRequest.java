package com.ra.base_spring_boot.dto.request.route;

import com.ra.base_spring_boot.model.enums.RouteStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateRouteRequest {
    private Integer departureStationId; // null = giữ nguyên
    private Integer arrivalStationId;
    private Double price;
    private Integer duration;
    private Integer distance;
    private RouteStatus status;
}
