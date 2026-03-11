package com.ra.base_spring_boot.controller.bus;

import com.ra.base_spring_boot.dto.request.company.*;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.bus.BusCompanyResponseDTO;
import com.ra.base_spring_boot.dto.response.company_station.CompanyStationItemDTO;
import com.ra.base_spring_boot.dto.response.company_station.CompanyStationMutationDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.model.enums.BusCompanyStatus;
import com.ra.base_spring_boot.services.BusCompanyService;
import com.ra.base_spring_boot.services.CompanyStationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/bus-companies")
@RequiredArgsConstructor
@Tag(name = "Bus Company ")
public class BusCompanyController {
    private final BusCompanyService busCompanyService;
    private final CompanyStationService companyStationService;

    @Operation(summary = "Create new bus company (admin)")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, value = "/create")
    public ResponseEntity<ApiResponse<BusCompanyResponseDTO>> createBusCompany(
            @RequestPart("companyName") String companyName,
            @RequestPart("descriptions") String descriptions,
            @RequestPart(value = "image") MultipartFile image
    ) {
        CreateBusCompanyRequest req = new CreateBusCompanyRequest();
        req.setCompanyName(companyName);
        req.setDescriptions(descriptions);
        req.setImage(image);

        ApiResponse<BusCompanyResponseDTO> res = busCompanyService.createBusCompany(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }


    @Operation(summary = "Update bus company (admin)")
    @PutMapping(value = "update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BusCompanyResponseDTO>> updateBusCompany(
            @PathVariable Integer id,
            @RequestPart(value = "companyName") String companyName,
            @RequestPart(value = "descriptions", required = false) String descriptions,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) {
        UpdateBusCompanyRequest req = UpdateBusCompanyRequest.builder()
                .companyName(companyName)
                .descriptions(descriptions)
                .image(image)
                .build();

        ApiResponse<BusCompanyResponseDTO> res = busCompanyService.updateBusCompany(id, req);
        return ResponseEntity.ok(res);
    }


    @Operation(summary = "List bus companies")
    @GetMapping
    public ApiResponse<PaginationResponse<BusCompanyResponseDTO>> listBusCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "ENABLED") BusCompanyStatus status
    ) {
        return busCompanyService.listBusCompanies(page, size, sort, keyword, status);
    }


    @Operation(summary = "Detail bus company")
    @GetMapping("/detail/{id}")
    public ApiResponse<BusCompanyResponseDTO> getBusCompanyById(@PathVariable Integer id) {
        return busCompanyService.getBusCompanyById(id);
    }

    @Operation(summary = "Delete a bus company (soft delete, set status = INACTIVE)")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteBusCompany(@PathVariable Integer id) {
        return busCompanyService.deleteBusCompany(id);
    }

    @GetMapping("/list/{stationId}")
    @Operation(summary = "List bus company by station")
    public ResponseEntity<ApiResponse<PaginationResponse<CompanyStationItemDTO>>> list(
            @PathVariable Integer stationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BusCompanyStatus status
    ) {
        return ResponseEntity.ok(
                companyStationService.listCompaniesByStation(stationId, page, size, sort, keyword, status)
        );
    }


    // đăng kí hoạt động cho nhà xe tại bến xe

    @PostMapping("/register")
    @Operation(summary = "Register company to station (admin)")
    public ResponseEntity<ApiResponse<CompanyStationMutationDTO>> register(
            @Valid @RequestBody RegisterCompanyStationRequest req) {
        return ResponseEntity.ok(companyStationService.register(req));
    }


    @PostMapping("/unregister")
    @Operation(summary = "Unregister company from station (admin)")
    public ResponseEntity<ApiResponse<CompanyStationMutationDTO>> unregister(
            @Valid @RequestBody UnregisterCompanyStationRequest req) {
        return ResponseEntity.ok(companyStationService.unregister(req));
    }

    @PutMapping("/sync")
    @Operation(summary = "Update company in station (admin)")
    public ResponseEntity<ApiResponse<CompanyStationMutationDTO>> sync(
            @Valid @RequestBody SyncCompanyStationsRequest req) {
        return ResponseEntity.ok(companyStationService.sync(req));
    }

}
