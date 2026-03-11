package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.req.BulkCreateSeatRequest;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.SeatResponse;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;
import com.ra.base_spring_boot.service.SeatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/buses/{busId}/seats")
@RequiredArgsConstructor
public class SeatController {

    private final SeatService seatService;

    @GetMapping
    public ApiResponse<PaginationResponse<SeatResponse>> list(
            @PathVariable Integer busId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String status
    ) {
        var data = seatService.listByBus(busId, page, size, status);
        return ApiResponse.success(data, "Lấy danh sách ghế thành công");
    }

    @PostMapping
    public ApiResponse<Void> bulkCreate(
            @PathVariable Integer busId,
            @RequestBody @Valid BulkCreateSeatRequest req
    ) {
        seatService.bulkCreate(busId, req);
        return ApiResponse.success(null, "Tạo ghế thành công");
    }

    @DeleteMapping("/{seatId}")
    public ApiResponse<Void> delete(
            @PathVariable Integer busId,
            @PathVariable Integer seatId
    ) {
        seatService.delete(busId, seatId);
        return ApiResponse.success(null, "Xoá ghế thành công");
    }
}