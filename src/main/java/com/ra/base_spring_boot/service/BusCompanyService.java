package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.req.BusCompanyRequest;
import com.ra.base_spring_boot.dto.resp.BusCompanyResponse;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;

import java.util.Optional;

public interface BusCompanyService {

    PaginationResponse<BusCompanyResponse> getAll(String search, int page, int size, String[] sort);

    Optional<BusCompanyResponse> getById(Integer id);

    BusCompanyResponse create(BusCompanyRequest req);

    Optional<BusCompanyResponse> update(Integer id, BusCompanyRequest req);

    boolean delete(Integer id);
}
