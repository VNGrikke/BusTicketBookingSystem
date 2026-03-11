package com.ra.base_spring_boot.controller.schedule;

import com.ra.base_spring_boot.dto.request.schedule.CreateScheduleRequest;
import com.ra.base_spring_boot.dto.request.schedule.UpdateScheduleRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.route.RouteResponseDTO;
import com.ra.base_spring_boot.dto.response.schedule.ScheduleResponseDTO;
import com.ra.base_spring_boot.model.enums.RouteStatus;
import com.ra.base_spring_boot.model.enums.ScheduleStatus;
import com.ra.base_spring_boot.services.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/schedules")
@Tag(name = "Schedule")
public class ScheduleController {

    private final ScheduleService scheduleService;

    @Operation(summary = "List Schedule")
    @GetMapping
    public ApiResponse<PaginationResponse<ScheduleResponseDTO>> listSchedule(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "OPEN") ScheduleStatus status
    ) {
        return scheduleService.listSchedule(page, size, sort, keyword, status);
    }

    @PostMapping("/create")
    @Operation(summary = "Create schedule (admin)")
    public ResponseEntity<ApiResponse<ScheduleResponseDTO>> create(
            @Valid @RequestBody CreateScheduleRequest req) {
        return ResponseEntity.ok(scheduleService.create(req));
    }

    @Operation(summary = "Update schedule")
    @PutMapping("/update/{id}")
    public ApiResponse<ScheduleResponseDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateScheduleRequest req
    ) {
        return scheduleService.update(id, req);
    }

    @Operation(summary = "Delete schedule ")
    @DeleteMapping("/delete/{id}")
    public ApiResponse<Void> delete(
            @PathVariable Integer id,
            @RequestParam(required = false) String reason
    ) {
        return scheduleService.delete(id, reason);
    }


    @Operation(summary = "Export Excel Schedule File by Day Range")
    @GetMapping("/export")
    public ResponseEntity<ByteArrayResource> exportExcelRange(
            @Parameter(description = "From (yyyy-MM-dd)", example = "2025-08-01",
                    schema = @Schema(type = "string", format = "date"))
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,

            @Parameter(description = "To (yyyy-MM-dd)", example = "2025-08-31",
                    schema = @Schema(type = "string", format = "date"))
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        byte[] bytes = scheduleService.exportSchedulesExcel(from, to);
        String filename = String.format("schedules_%s_to_%s.xlsx", from, to);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentLength(bytes.length)
                .body(new ByteArrayResource(bytes));
    }

    @Operation(summary = "Export Excel Schedule File by Day")
    @GetMapping("/export/day")
    public ResponseEntity<ByteArrayResource> exportExcelByDay(
            @Parameter(description = "Date (yyyy-MM-dd)", example = "2025-08-21",
                    schema = @Schema(type = "string", format = "date"))
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        byte[] bytes = scheduleService.exportSchedulesExcel(date, date);
        String filename = String.format("schedules_%s.xlsx", date);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentLength(bytes.length)
                .body(new ByteArrayResource(bytes));
    }
}
