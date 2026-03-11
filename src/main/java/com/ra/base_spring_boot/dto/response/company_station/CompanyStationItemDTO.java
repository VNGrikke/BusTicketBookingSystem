package com.ra.base_spring_boot.dto.response.company_station;

import com.ra.base_spring_boot.model.enums.BusCompanyStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyStationItemDTO {
    private Integer companyId;
    private String companyName;
    private String image;
    private String descriptions;

    private BusCompanyStatus status;
    private LocalDateTime companyCreatedAt;

    // info bến
    private Integer stationId;
    private String stationName;
}
