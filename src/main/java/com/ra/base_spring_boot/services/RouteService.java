package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.route.CreateRouteRequest;
import com.ra.base_spring_boot.dto.request.route.UpdateRouteRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.route.RouteResponseDTO;
import com.ra.base_spring_boot.model.enums.RouteStatus;

public interface RouteService {
    ApiResponse<PaginationResponse<RouteResponseDTO>> listRoutes(
            int page, int size, String sort, String keyword, RouteStatus status
    );

    ApiResponse<RouteResponseDTO> getRouteById(Integer id);
    ApiResponse<RouteResponseDTO> createRoute(CreateRouteRequest req);
    ApiResponse<Void> deleteRouteById(Integer id);

    ApiResponse<RouteResponseDTO> updateRoute(Integer id, UpdateRouteRequest req);
}
