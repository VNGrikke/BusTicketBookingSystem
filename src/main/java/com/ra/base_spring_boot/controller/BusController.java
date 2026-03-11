package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.req.BusCreateRequest;
import com.ra.base_spring_boot.dto.req.BusUpdateRequest;
import com.ra.base_spring_boot.dto.resp.BusDTO;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.service.BusService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/buses")
@RequiredArgsConstructor
public class BusController {
    private final BusService busService;
    @Operation(summary = "Lấy danh sách xe (phân trang, tìm kiếm, sắp xếp)")
    @GetMapping
    public ApiResponse<PaginationResponse<BusDTO>> getAll(@RequestParam(defaultValue = "") String search,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(defaultValue = "id,asc") String[] sort) {
        PaginationResponse<BusDTO> data = busService.getAll(search, page, size, sort);
        return ApiResponse.success(data, "Lấy danh sách thành công");
    }

    @Operation(summary = "Lấy chi tiết xe theo ID")
    @GetMapping("/{id}")
    public ApiResponse<BusDTO> getById(@PathVariable Integer id) {
        BusDTO data = busService.getById(id);
        return ApiResponse.success(data, "Lấy chi tiết xe thành công");
    }

    @Operation(summary = "Thêm mới xe")
    @PostMapping
    public ApiResponse<BusDTO> create(@Valid @RequestBody BusCreateRequest request) {
        BusDTO data = busService.create(request);
        return ApiResponse.success(data, "Thêm mới xe thành công");
    }

    @Operation(summary = "Cập nhật xe")
    @PutMapping("/{id}")
    public ApiResponse<BusDTO> update(@PathVariable Integer id, @Valid @RequestBody BusUpdateRequest request) {
        BusDTO data = busService.update(id, request);
        return ApiResponse.success(data, "Cập nhật xe thành công");
    }

    @Operation(summary = "Xóa xe (chuyển trạng thái INACTIVE)")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Integer id) {
        busService.softDelete(id);
        return ApiResponse.success(null, "Xóa xe thành công");
    }
}
