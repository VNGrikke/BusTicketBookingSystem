package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularCompanyDTO;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularRouteDTO;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularStationDTO;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.TicketSearchDTO;
import com.ra.base_spring_boot.model.entity.TicketSnapshot;

import java.time.LocalDate;
import java.util.List;

public interface TicketSnapshotService {
    ApiResponse<List<PopularRouteDTO>> findTop5PopularRoutes();
    ApiResponse<List<PopularStationDTO>> findTop5DepartureStations();
    ApiResponse<List<PopularCompanyDTO>> findTop5Companies();;
}
