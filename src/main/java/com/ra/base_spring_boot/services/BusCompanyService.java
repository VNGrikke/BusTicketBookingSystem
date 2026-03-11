package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.request.company.CreateBusCompanyRequest;
import com.ra.base_spring_boot.dto.request.company.UpdateBusCompanyRequest;
import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.bus.BusCompanyResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.model.enums.BusCompanyStatus;

public interface BusCompanyService {
    ApiResponse<BusCompanyResponseDTO> createBusCompany(CreateBusCompanyRequest req);

    ApiResponse<BusCompanyResponseDTO> updateBusCompany(Integer id, UpdateBusCompanyRequest req);

    ApiResponse<PaginationResponse<BusCompanyResponseDTO>> listBusCompanies(
            int page, int size, String sort, String keyword, BusCompanyStatus status);

    ApiResponse<BusCompanyResponseDTO> getBusCompanyById(Integer id);
    ApiResponse<Void>  deleteBusCompany(Integer id);
}
