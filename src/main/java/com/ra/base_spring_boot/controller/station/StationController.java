package com.ra.base_spring_boot.controller.station;

import com.ra.base_spring_boot.dto.request.station.CreateStationRequest;
import com.ra.base_spring_boot.dto.request.station.UpdateStationRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.bus.BusCompanyResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.dto.response.station.StationResponseDTO;
import com.ra.base_spring_boot.model.enums.StationStatus;
import com.ra.base_spring_boot.services.StationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/stations")
@RequiredArgsConstructor
@Tag(name = "Station")
public class StationController {
    private final StationService stationService;

    @Operation(summary = "Create new station (admin)")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, path = "/create")
    public ResponseEntity<ApiResponse<StationResponseDTO>> createStation(
            @RequestPart("name") String name,
            @RequestPart("descriptions") String descriptions,
            @RequestPart("location") String location,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestPart(value = "wallPaperFile", required = false) MultipartFile wallPaperFile
    ) {
        CreateStationRequest dto = CreateStationRequest.builder()
                .name(name)
                .descriptions(descriptions)
                .location(location)
                .file(file)
                .wallPaperFile(wallPaperFile)
                .build();

        ApiResponse<StationResponseDTO> res = stationService.createStation(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }


    @Operation(summary = "Update station info (admin)")
    @PutMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<StationResponseDTO>> updateStation(
            @PathVariable Integer id,
            @RequestPart("name") String name,
            @RequestPart(value = "descriptions", required = false) String descriptions,
            @RequestPart(value = "location", required = false) String location,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestPart(value = "wallPaperFile", required = false) MultipartFile wallPaperFile
    ) {
        UpdateStationRequest dto = UpdateStationRequest.builder()
                .name(name)
                .descriptions(descriptions)
                .location(location)
                .file(file)
                .wallPaperFile(wallPaperFile)
                .build();

        ApiResponse<StationResponseDTO> res = stationService.updateStation(id, dto);
        return ResponseEntity.ok(res);
    }



    @Operation(summary = "List stations")
    @GetMapping
    public ApiResponse<PaginationResponse<StationResponseDTO>> listStations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "ENABLED") StationStatus status
    ) {
        return stationService.listStations(page, size, sort, keyword, status);
    }

    @Operation(summary = "Detail station")
    @GetMapping("/detail/{id}")
    public ApiResponse<StationResponseDTO> getStationById(@PathVariable Integer id) {
        return stationService.getStationById(id);
    }

    @Operation(summary = "Delete station")
    @DeleteMapping("/delete/{id}")
    public ApiResponse<Void> deleteStation(@PathVariable Integer id) {
        return stationService.deleteStationById(id);
    }
}
