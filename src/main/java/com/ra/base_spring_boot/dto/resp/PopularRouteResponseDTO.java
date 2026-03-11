package com.ra.base_spring_boot.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PopularRouteResponseDTO {
    private Integer routeId;
    private String departureStationName;
    private String departureLocation;
    private String arrivalStationName;
    private String arrivalLocation;
    private Long ticketCount;

    // Nếu cần constructor không tham số
    public PopularRouteResponseDTO() {}
}
