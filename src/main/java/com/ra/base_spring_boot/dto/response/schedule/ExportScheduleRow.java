package com.ra.base_spring_boot.dto.response.schedule;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
@Setter
public class ExportScheduleRow {
    private final String routeName;
    private final String companyName;
    private final LocalDateTime departureTime;
}