package com.ra.base_spring_boot.controller.route;

import com.ra.base_spring_boot.dto.request.route.CreateRouteRequest;
import com.ra.base_spring_boot.dto.request.route.UpdateRouteRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.route.RouteResponseDTO;
import com.ra.base_spring_boot.model.enums.RouteStatus;
import com.ra.base_spring_boot.services.RouteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
@Tag(name = "Route")
public class RouteController {

    private final RouteService routeService;

    @Operation(summary = "List routes")
    @GetMapping
    public ApiResponse<PaginationResponse<RouteResponseDTO>> listRoutes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "ENABLED") RouteStatus status
    ) {
        return routeService.listRoutes(page, size, sort, keyword, status);
    }


    @Operation(summary = "Get route detail")
    @GetMapping("/detail/{id}")
    public ApiResponse<RouteResponseDTO> getRouteById(@PathVariable Integer id) {
        return routeService.getRouteById(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete route detail")
    public ApiResponse<Void> deleteRoute(@PathVariable Integer id) {
        return routeService.deleteRouteById(id);
    }

    @Operation(summary = "Create new route (admin)")
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<RouteResponseDTO>> createRoute(
            @Valid @RequestBody CreateRouteRequest req
    ) {
        ApiResponse<RouteResponseDTO> res = routeService.createRoute(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @Operation(summary = "Update route (admin)")
    @PutMapping("/update/{id}")
    public ApiResponse<RouteResponseDTO> updateRoute(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateRouteRequest req
    ) {
        return routeService.updateRoute(id, req);
    }

}
