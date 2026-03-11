package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularCompanyDTO;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularRouteDTO;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.PopularStationDTO;
import com.ra.base_spring_boot.dto.response.ticketSnapshot.TicketSearchDTO;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.entity.TicketSnapshot;
import com.ra.base_spring_boot.repository.station.StationRepo;
import com.ra.base_spring_boot.repository.ticket.TicketSnapshotRepo;
import com.ra.base_spring_boot.services.TicketSnapshotService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketSnapshotServiceImpl implements TicketSnapshotService {

    private final TicketSnapshotRepo ticketSnapshotRepo;
    private final StationRepo stationRepo;

    @Override
    public ApiResponse<List<PopularRouteDTO>> findTop5PopularRoutes() {
        List<Object[]> results = ticketSnapshotRepo.findTop5PopularRoutesRaw();

        if (results.isEmpty()) {
            throw new HttpNotFound("No popular route found.");
        }

        List<PopularRouteDTO> items = results.stream()
                .map(row -> PopularRouteDTO.builder()
                        .routeId(((Number) row[0]).longValue())
                        .departureStationName((String) row[1])
                        .arrivalStationName((String) row[2])
                        .ticketCount(((Number) row[3]).longValue())
                        .build())
                .collect(Collectors.toList());

        return ApiResponse.success(items, "The list of the most popular routes.");
    }

    @Override
    public ApiResponse<List<PopularStationDTO>> findTop5DepartureStations() {
        List<Object[]> results = ticketSnapshotRepo.findTop5DepartureStationsRaw();

        if (results == null || results.isEmpty()) {
            throw new HttpNotFound("No common departure bus station found.");
        }

        List<PopularStationDTO> items = results.stream()
                .map(row -> PopularStationDTO.builder()
                        .stationName((String) row[0])
                        .ticketCount(((Number) row[1]).longValue())
                        .build())
                .collect(Collectors.toList());

        return ApiResponse.success(items, "List of the 5 bus stations with the highest ticket sales.");
    }



    @Override
    public ApiResponse<List<PopularCompanyDTO>> findTop5Companies() {
        List<Object[]> results = ticketSnapshotRepo.findTop5CompaniesRaw();

        if (results.isEmpty()) {
            throw new HttpNotFound("No popular bus stations found.");
        }

        List<PopularCompanyDTO> items = results.stream()
                .map(row -> PopularCompanyDTO.builder()
                        .companyId(((Number) row[0]).longValue())
                        .companyName((String) row[1])
                        .ticketCount(((Number) row[2]).longValue())
                        .build())
                .collect(Collectors.toList());

        return ApiResponse.success(items, "List of the 5 most popular bus companies.");
    }


}

