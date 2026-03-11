package com.ra.base_spring_boot.service.impl;

import com.ra.base_spring_boot.dto.req.RouteRequestDTO;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.RouteResponseDTO;
import com.ra.base_spring_boot.dto.resp.page.PagedResultDTO;
import com.ra.base_spring_boot.dto.resp.page.PaginationDTO;
import com.ra.base_spring_boot.model.entity.Route;
import com.ra.base_spring_boot.model.entity.Station;
import com.ra.base_spring_boot.repository.RouteRepository;
import com.ra.base_spring_boot.repository.StationRepository;
import com.ra.base_spring_boot.service.RouteService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class RouteServiceImpl implements RouteService {

    private final RouteRepository routeRepository;
    private final StationRepository stationRepository;

    @Override
    public ApiResponse<PagedResultDTO<RouteResponseDTO>> getAll(String search, int page, int size, String[] sort) {
        Sort.Direction direction = sort.length > 1 && sort[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort[0]));

        Page<Route> routePage;
        if (search != null && !search.trim().isEmpty()) {
            routePage = routeRepository.findByDepartureStation_NameContainingIgnoreCaseOrArrivalStation_NameContainingIgnoreCase(
                    search, search, pageable
            );
        } else {
            routePage = routeRepository.findAll(pageable);
        }

        List<RouteResponseDTO> routes = routePage.getContent()
                .stream()
                .map(this::toResponseDTO)
                .toList();

        PaginationDTO pagination = PaginationDTO.builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(routePage.getTotalPages())
                .totalItems(routePage.getTotalElements())
                .build();

        PagedResultDTO<RouteResponseDTO> result = PagedResultDTO.<RouteResponseDTO>builder()
                .items(routes)
                .pagination(pagination)
                .build();

        return ApiResponse.success(result, "Danh sách tuyến đường");
    }

    @Override
    @Transactional
    public ApiResponse<RouteResponseDTO> create(RouteRequestDTO dto) {
        if (dto.getDepartureStationId().equals(dto.getArrivalStationId())) {
            throw new RuntimeException("Bến đi và bến đến không được trùng nhau");
        }

        Station departure = stationRepository.findById(dto.getDepartureStationId())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy bến đi"));
        Station arrival = stationRepository.findById(dto.getArrivalStationId())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy bến đến"));

        Route route = new Route();
        route.setDepartureStation(departure);
        route.setArrivalStation(arrival);
        route.setPrice(dto.getPrice());
        route.setDuration(dto.getDuration());
        route.setDistance(dto.getDistance());

        Route saved = routeRepository.save(route);
        return ApiResponse.success(toResponseDTO(saved), "Tạo tuyến đường thành công");
    }

    @Override
    @Transactional
    public ApiResponse<RouteResponseDTO> update(Integer id, RouteRequestDTO dto) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy tuyến đường"));

        if (dto.getDepartureStationId().equals(dto.getArrivalStationId())) {
            throw new RuntimeException("Bến đi và bến đến không được trùng nhau");
        }

        Station departure = stationRepository.findById(dto.getDepartureStationId())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy bến đi"));
        Station arrival = stationRepository.findById(dto.getArrivalStationId())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy bến đến"));

        route.setDepartureStation(departure);
        route.setArrivalStation(arrival);
        route.setPrice(dto.getPrice());
        route.setDuration(dto.getDuration());
        route.setDistance(dto.getDistance());

        Route updated = routeRepository.save(route);
        return ApiResponse.success(toResponseDTO(updated), "Cập nhật tuyến đường thành công");
    }

    @Override
    public ApiResponse<RouteResponseDTO> getById(Integer id) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy tuyến đường"));
        return ApiResponse.success(toResponseDTO(route), "Chi tiết tuyến đường");
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy tuyến đường"));
        routeRepository.delete(route);
    }

    private RouteResponseDTO toResponseDTO(Route route) {
        return RouteResponseDTO.builder()
                .id(route.getId())
                .departureStationName(route.getDepartureStation().getName())
                .arrivalStationName(route.getArrivalStation().getName())
                .price(route.getPrice())
                .duration(route.getDuration())
                .distance(route.getDistance())
                .build();
    }

}
