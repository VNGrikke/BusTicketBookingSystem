package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.req.StationDto;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;
import com.ra.base_spring_boot.model.entity.Station;

public interface StationService {
    Station findById(Integer id);
    Station save(StationDto stationDto);
    Station update(Integer id, StationDto stationDto);
    void delete(Integer id);
    PaginationResponse<StationDto> findAllWithPagination(int page, int size, String name, String sortBy, String direction);
}
