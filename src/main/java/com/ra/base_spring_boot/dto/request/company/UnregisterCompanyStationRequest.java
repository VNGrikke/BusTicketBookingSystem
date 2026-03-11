package com.ra.base_spring_boot.dto.request.company;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class UnregisterCompanyStationRequest {
    @NotNull(message = "Company ID must not be null")
    private Integer companyId;

    @NotNull(message = "Station ID must not be null")
    private Integer stationId;
}