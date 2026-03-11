package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.seat.CreateSeatRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.seat.SeatResponseDTO;
import com.ra.base_spring_boot.model.enums.SeatStatus;
import jakarta.validation.Valid;

public interface SeatService {
    ApiResponse<PaginationResponse<SeatResponseDTO>> listSeatsByBus(
            Integer busId, int page, int size, String sort, String keyword, SeatStatus status
    );

    ApiResponse<SeatResponseDTO> createSeat(Integer busId, CreateSeatRequest req);
    ApiResponse<Void> deleteSeat(Integer id);
}

