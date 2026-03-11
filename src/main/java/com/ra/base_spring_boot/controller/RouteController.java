package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.req.RouteRequestDTO;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.RouteResponseDTO;
import com.ra.base_spring_boot.dto.resp.page.PagedResultDTO;
import com.ra.base_spring_boot.service.RouteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;

    @GetMapping
    public ApiResponse<PagedResultDTO<RouteResponseDTO>> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        return routeService.getAll(search, page, size, sort);
    }

    @PostMapping
    public ApiResponse<RouteResponseDTO> create(@RequestBody RouteRequestDTO dto) {
        return routeService.create(dto);
    }

    @PutMapping("/{id}")
    public ApiResponse<RouteResponseDTO> update(
            @PathVariable Integer id,
            @RequestBody RouteRequestDTO dto
    ) {
        return routeService.update(id, dto);
    }

    @GetMapping("/{id}")
    public ApiResponse<RouteResponseDTO> getById(@PathVariable Integer id) {
        return routeService.getById(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        routeService.delete(id);
    }
}
