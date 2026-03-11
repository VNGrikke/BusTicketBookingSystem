package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.schedule.CreateScheduleRequest;
import com.ra.base_spring_boot.dto.request.schedule.UpdateScheduleRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.schedule.ScheduleResponseDTO;
import com.ra.base_spring_boot.model.enums.RouteStatus;
import com.ra.base_spring_boot.model.enums.ScheduleStatus;

import java.time.LocalDate;

public interface ScheduleService {
    ApiResponse<ScheduleResponseDTO> create(CreateScheduleRequest req);

    byte[] exportSchedulesExcel(LocalDate from, LocalDate to);
    ApiResponse<PaginationResponse<ScheduleResponseDTO>> listSchedule(
            int page, int size, String sort, String keyword, ScheduleStatus status
    );

    ApiResponse<ScheduleResponseDTO> update(Integer id, UpdateScheduleRequest req);
    ApiResponse<Void> delete(Integer id,  String reason);

    ApiResponse<PaginationResponse<ScheduleResponseDTO>> searchSchedules(
            Integer fromStationId, Integer toStationId, LocalDate date,
            int page, int size, String sort
    );
}
