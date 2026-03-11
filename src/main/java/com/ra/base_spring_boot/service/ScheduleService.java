package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.req.ScheduleRequestDTO;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;
import com.ra.base_spring_boot.dto.resp.ScheduleResponseDTO;

public interface ScheduleService {
    PaginationResponse<ScheduleResponseDTO> getAllSchedules(String search, int page, int size, String[] sort);
    ScheduleResponseDTO createSchedule(ScheduleRequestDTO dto);
    ScheduleResponseDTO updateSchedule(Integer id, ScheduleRequestDTO dto);
    ScheduleResponseDTO getScheduleById(Integer id);
    void deleteSchedule(Integer id);

}