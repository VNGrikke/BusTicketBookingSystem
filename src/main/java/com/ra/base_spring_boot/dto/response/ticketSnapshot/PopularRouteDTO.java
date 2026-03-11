package com.ra.base_spring_boot.dto.response.ticketSnapshot;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class PopularRouteDTO {

    // ID tuyến đường hoặc nhà xe
    private Long routeId;
    // Tổng số vé
    private Long ticketCount;
    private String departureStationName;
    private String arrivalStationName;
}