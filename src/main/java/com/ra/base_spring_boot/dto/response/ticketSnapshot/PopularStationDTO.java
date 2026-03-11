package com.ra.base_spring_boot.dto.response.ticketSnapshot;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PopularStationDTO {
    private String stationName;
    private Long ticketCount;
}

