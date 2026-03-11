package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.req.BusCreateRequest;
import com.ra.base_spring_boot.dto.req.BusUpdateRequest;
import com.ra.base_spring_boot.dto.resp.BusDTO;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;

public interface BusService {
    PaginationResponse<BusDTO> getAll(String search, int page, int size, String[] sort);
    BusDTO create(BusCreateRequest request);
    BusDTO update(Integer id, BusUpdateRequest request);
    void softDelete(Integer id);
    BusDTO getById(Integer id);
}
