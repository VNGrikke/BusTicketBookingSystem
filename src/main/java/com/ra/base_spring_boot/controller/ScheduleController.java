package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.req.ScheduleRequestDTO;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;
import com.ra.base_spring_boot.dto.resp.ScheduleResponseDTO;
import com.ra.base_spring_boot.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class ScheduleController {

    private final ScheduleService scheduleService;

    @Operation(summary = "Lấy danh sách lịch trình (phân trang, tìm kiếm, sắp xếp)")
    @GetMapping
    public ApiResponse<PaginationResponse<ScheduleResponseDTO>> getAll(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        PaginationResponse<ScheduleResponseDTO> data = scheduleService.getAllSchedules(search, page, size, sort);
        return ApiResponse.success(data, "Lấy danh sách lịch trình thành công");
    }

    @Operation(summary = "Lấy chi tiết lịch trình theo ID")
    @GetMapping("/{id}")
    public ApiResponse<ScheduleResponseDTO> getById(@PathVariable Integer id) {
        ScheduleResponseDTO data = scheduleService.getScheduleById(id);
        return ApiResponse.success(data, "Lấy chi tiết lịch trình thành công");
    }

    @Operation(summary = "Thêm mới lịch trình")
    @PostMapping
    public ApiResponse<ScheduleResponseDTO> create(@Valid @RequestBody ScheduleRequestDTO request) {
        ScheduleResponseDTO data = scheduleService.createSchedule(request);
        return ApiResponse.success(data, "Thêm mới lịch trình thành công");
    }

    @Operation(summary = "Cập nhật lịch trình")
    @PutMapping("/{id}")
    public ApiResponse<ScheduleResponseDTO> update(@PathVariable Integer id, @Valid @RequestBody ScheduleRequestDTO request) {
        ScheduleResponseDTO data = scheduleService.updateSchedule(id, request);
        return ApiResponse.success(data, "Cập nhật lịch trình thành công");
    }

    @Operation(summary = "Xóa lịch trình")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Integer id) {
        scheduleService.deleteSchedule(id);
        return ApiResponse.success(null, "Xóa lịch trình thành công");
    }
}