package com.ra.base_spring_boot.controller.homeController;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.schedule.ScheduleResponseDTO;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularCompanyDTO;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularRouteDTO;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularStationDTO;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.TicketSearchDTO;
import com.ra.base_spring_boot.model.entity.TicketSnapshot;
import com.ra.base_spring_boot.services.ScheduleService;
import com.ra.base_spring_boot.services.TicketSnapshotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/home")
@RequiredArgsConstructor
public class HomeController {

    private final TicketSnapshotService ticketSnapshotService;
    private final ScheduleService scheduleService;

    @GetMapping("/popular-routes")
    public ApiResponse<List<PopularRouteDTO>> getTop5PopularRoutes() {
        return ticketSnapshotService.findTop5PopularRoutes();
    }

    @GetMapping("/popular-stations")
    public ApiResponse<List<PopularStationDTO>> getTop5PopularStations() {
        return ticketSnapshotService.findTop5DepartureStations();
    }

    @GetMapping("/popular-companies")
    public ApiResponse<List<PopularCompanyDTO>> getTop5PopularCompanies() {
        return ticketSnapshotService.findTop5Companies();
    }

    @GetMapping("/search")
    public ApiResponse<PaginationResponse<ScheduleResponseDTO>> search(
            @RequestParam(required = true) Integer fromStationId,
            @RequestParam(required = true) Integer toStationId,
            @Parameter(description = "Departure date (yyyy-MM-dd)", example = "2025-09-10",
                    schema = @Schema(type = "string", format = "date"))
            @RequestParam(required = true)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sort
    ) {
        return scheduleService.searchSchedules(fromStationId, toStationId, date, page, size, sort);
    }


}