package com.ra.base_spring_boot.controller;
import com.ra.base_spring_boot.dto.req.StationDto;
import com.ra.base_spring_boot.dto.resp.ApiResponse;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;
import com.ra.base_spring_boot.model.entity.Station;
import com.ra.base_spring_boot.service.StationService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/stations")
public class StationController {

    @Autowired
    private StationService stationService;


    @Operation(summary = "Lấy danh sách bến xe (phân trang, tìm kiếm, sắp xếp)")
    @GetMapping
    public ApiResponse<PaginationResponse<StationDto>> getAllStations(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "ASC") String direction
    ) {
        PaginationResponse<StationDto> responseData = stationService.findAllWithPagination(page - 1, 5, name, "name", direction);
        return ApiResponse.success(responseData, "Lấy danh sách bến xe thành công");
    }

    @Operation(summary = "Lấy chi tiết bến xe theo ID")
    @GetMapping("/{id}")
    public ResponseEntity<Station> getStationById(@PathVariable Integer id) {
        return ResponseEntity.ok(stationService.findById(id));
    }

    @Operation(summary = "Thêm mới bến xe")
    @PostMapping
    public ResponseEntity<Station> createStation(@Valid @RequestBody StationDto stationDto) {
        return ResponseEntity.ok(stationService.save(stationDto));
    }

    @Operation(summary = "Cập nhật bến xe")
    @PutMapping("/{id}")
    public ResponseEntity<Station> updateStation(@PathVariable Integer id, @Valid @RequestBody StationDto stationDto) {
        return ResponseEntity.ok(stationService.update(id, stationDto));
    }

    @Operation(summary = "Xóa bến xe")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStation(@PathVariable Integer id) {
        stationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
