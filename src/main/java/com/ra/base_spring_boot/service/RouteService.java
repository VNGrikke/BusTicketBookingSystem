package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.req.RouteRequestDTO;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.RouteResponseDTO;
import com.ra.base_spring_boot.dto.resp.page.PagedResultDTO;

public interface RouteService {
    ApiResponse<PagedResultDTO<RouteResponseDTO>> getAll(String search, int page, int size, String[] sort);
    ApiResponse<RouteResponseDTO> create(RouteRequestDTO dto);
    ApiResponse<RouteResponseDTO> update(Integer id, RouteRequestDTO dto);
    ApiResponse<RouteResponseDTO> getById(Integer id);
    void delete(Integer id);
}
