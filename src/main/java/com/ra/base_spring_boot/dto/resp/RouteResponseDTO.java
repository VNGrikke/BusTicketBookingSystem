package com.ra.base_spring_boot.dto.resp;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RouteResponseDTO {
    private Integer id;
    private String departureStationName;
    private String arrivalStationName;
    private Double price;
    private Integer duration;
    private Integer distance;
}
