package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.BannerResponseDTO;
import com.ra.base_spring_boot.dto.resp.PopularRouteResponseDTO;
import com.ra.base_spring_boot.dto.resp.PopularBusCompanyDTO;
import com.ra.base_spring_boot.dto.resp.PopularStationDTO;
import com.ra.base_spring_boot.dto.resp.StationLocationDTO;
import com.ra.base_spring_boot.service.HomeService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/home")
@RequiredArgsConstructor
public class HomeController {
    private final HomeService homeService;

    @Operation(summary = "Lấy danh sách banner đang active")
    @GetMapping("/banners")
    public ApiResponse<List<BannerResponseDTO>> getActiveBanners() {
        List<BannerResponseDTO> banners = homeService.getActiveBanners();
        return ApiResponse.success(banners, "Lấy danh sách banner thành công");
    }

    @Operation(summary = "Lấy danh sách tuyến đường phổ biến")
    @GetMapping("/popular-routes")
    public ApiResponse<List<PopularRouteResponseDTO>> getPopularRoutes() {
        List<PopularRouteResponseDTO> routes = homeService.getPopularRoutes();
        return ApiResponse.success(routes, "Lấy danh sách tuyến đường phổ biến thành công");
    }

    @Operation(summary = "Lấy danh sách nhà xe phổ biến")
    @GetMapping("/popular-bus-companies")
    public ApiResponse<List<PopularBusCompanyDTO>> getPopularBusCompanies() {
        List<PopularBusCompanyDTO> companies = homeService.getPopularBusCompanies();
        return ApiResponse.success(companies, "Lấy danh sách nhà xe phổ biến thành công");
    }

    @Operation(summary = "Lấy danh sách bến xe phổ biến")
    @GetMapping("/popular-stations")
    public ApiResponse<List<PopularStationDTO>> getPopularStations() {
        List<PopularStationDTO> stations = homeService.getPopularStations();
        return ApiResponse.success(stations, "Lấy danh sách bến xe phổ biến thành công");
    }

    @Operation(summary = "Lấy danh sách location trong station để tìm kiếm tuyến đường")
    @GetMapping("/search")
    public ApiResponse<List<StationLocationDTO>> getStationLocations() {
        List<StationLocationDTO> locations = homeService.getStationLocations();
        return ApiResponse.success(locations, "Lấy danh sách location thành công");
    }
}
