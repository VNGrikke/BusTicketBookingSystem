package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.station.CreateStationRequest;
import com.ra.base_spring_boot.dto.request.station.UpdateStationRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.bus.BusCompanyResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.station.StationResponseDTO;
import com.ra.base_spring_boot.model.enums.StationStatus;

public interface StationService {
    ApiResponse<StationResponseDTO> createStation(CreateStationRequest stationDto);

    ApiResponse<StationResponseDTO> updateStation(Integer id, UpdateStationRequest dto);

    ApiResponse<PaginationResponse<StationResponseDTO>> listStations(int page, int size, String sort, String keyword, StationStatus status);

    ApiResponse<StationResponseDTO> getStationById(Integer id);
    ApiResponse<Void>  deleteStationById(Integer id);
}
