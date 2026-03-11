package com.ra.base_spring_boot.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PopularStationDTO {
    private Integer stationId;
    private String stationName;
    private String address;
    private Long ticketCount;
}

