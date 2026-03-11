package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.company.SyncCompanyStationsRequest;
import com.ra.base_spring_boot.dto.request.company.UnregisterCompanyStationRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.company_station.CompanyStationItemDTO;
import com.ra.base_spring_boot.dto.response.company_station.CompanyStationMutationDTO;
import com.ra.base_spring_boot.dto.request.company.RegisterCompanyStationRequest;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.model.enums.BusCompanyStatus;

public interface CompanyStationService {
    ApiResponse<PaginationResponse<CompanyStationItemDTO>> listCompaniesByStation(
            Integer stationId,
            int page,
            int size,
            String sort,
            String keyword,
            BusCompanyStatus status
    );


    ApiResponse<CompanyStationMutationDTO> register(RegisterCompanyStationRequest req);


    ApiResponse<CompanyStationMutationDTO> unregister(UnregisterCompanyStationRequest req);

    ApiResponse<CompanyStationMutationDTO> sync(SyncCompanyStationsRequest req);
}
