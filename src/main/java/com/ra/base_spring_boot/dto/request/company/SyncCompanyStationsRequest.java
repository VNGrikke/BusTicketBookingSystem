package com.ra.base_spring_boot.dto.request.company;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class SyncCompanyStationsRequest {
    @NotNull(message = "Company ID must not be null")
    private Integer companyId;

    @NotNull(message = "Station IDs must not be null")
    @Size(min = 0, message = "There must be at least 0 station IDs")
    private Set<Integer> stationIds;
}