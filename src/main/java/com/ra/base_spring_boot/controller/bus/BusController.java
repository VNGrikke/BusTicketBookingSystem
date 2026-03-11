package com.ra.base_spring_boot.controller.bus;

import com.ra.base_spring_boot.dto.request.bus.CreateBusRequest;
import com.ra.base_spring_boot.dto.request.bus.UpdateBusRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.bus.BusResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.model.enums.BusStatus;
import com.ra.base_spring_boot.services.BusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/buses")
@RequiredArgsConstructor
@Tag(name = "Bus")
public class BusController {
    private final BusService busService;

    @Operation(summary = "Create new bus (admin)")
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<BusResponseDTO>> createBus(
            @Valid @RequestBody CreateBusRequest request
    ) {
        ApiResponse<BusResponseDTO> res = busService.createBus(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }


    @Operation(summary = "Update bus (admin)")
    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse<BusResponseDTO>> updateBus(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateBusRequest request
    ) {
        ApiResponse<BusResponseDTO> res = busService.updateBus(id, request);
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Delete bus (admin)")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBus(
            @PathVariable Integer id
    ) {
        ApiResponse<Void> res = busService.deleteBus(id);
        return ResponseEntity.ok(res);
    }


    @Operation(summary = "List buses")
    @GetMapping
    public ApiResponse<PaginationResponse<BusResponseDTO>> listBuses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "ENABLED") BusStatus status
    ) {
        return busService.listBuses(page, size, sort, keyword, status);
    }

}
