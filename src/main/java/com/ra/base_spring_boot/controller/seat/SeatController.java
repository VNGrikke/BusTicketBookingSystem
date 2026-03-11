package com.ra.base_spring_boot.controller.seat;

import com.ra.base_spring_boot.dto.request.seat.CreateSeatRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.seat.SeatResponseDTO;
import com.ra.base_spring_boot.model.enums.SeatStatus;
import com.ra.base_spring_boot.services.SeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/seats")
@RequiredArgsConstructor
@Tag(name = "Seat")
public class SeatController {

    private final SeatService seatService;

    @Operation(summary = "List seats by bus")
    @GetMapping("/list/{busId}")
    public ApiResponse<PaginationResponse<SeatResponseDTO>> listSeatsByBus(
            @PathVariable Integer busId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) SeatStatus status
    ) {
        return seatService.listSeatsByBus(busId, page, size, sort, keyword, status);
    }

    @Operation(summary = "Create new seat for a bus (admin)")
    @PostMapping("/create/{busId}")
    public ResponseEntity<ApiResponse<SeatResponseDTO>> createSeat(
            @PathVariable Integer busId,
            @Valid @RequestBody CreateSeatRequest req
    ) {
        ApiResponse<SeatResponseDTO> res = seatService.createSeat(busId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }
    @Operation(summary = "Delete a seat (admin)")
    @DeleteMapping("/delete/{seatId}")
    public ApiResponse<Void> deleteSeat(
            @PathVariable Integer seatId
    ) {
        return seatService.deleteSeat(seatId);
    }

}
