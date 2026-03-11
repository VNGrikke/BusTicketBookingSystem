package com.ra.base_spring_boot.dto.response.company_station;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyStationMutationDTO {
    private Integer companyId;
    private String companyName;
    private Integer stationId;
    private String stationName;
    private String action;          // "ATTACH" | "DETACH" | "SYNC"
    private LocalDateTime timestamp;
}