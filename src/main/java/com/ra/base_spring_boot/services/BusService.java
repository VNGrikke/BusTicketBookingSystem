package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.bus.CreateBusRequest;
import com.ra.base_spring_boot.dto.request.bus.UpdateBusRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.bus.BusResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.route.RouteResponseDTO;
import com.ra.base_spring_boot.model.enums.AutoGenerateSeats;
import com.ra.base_spring_boot.model.enums.BusStatus;

public interface BusService {
    ApiResponse<BusResponseDTO> createBus (CreateBusRequest request);
    ApiResponse<BusResponseDTO> updateBus(Integer id, UpdateBusRequest req);

    ApiResponse<PaginationResponse<BusResponseDTO>> listBuses(
            int page, int size, String sort, String keyword, BusStatus status);
    ApiResponse<Void> deleteBus (Integer id);
}
