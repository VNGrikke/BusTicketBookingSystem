package com.ra.base_spring_boot.dto.req;


import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RouteRequestDTO {
    private Integer departureStationId;
    private Integer arrivalStationId;
    private Double price;
    private Integer duration;
    private Integer distance;
}
