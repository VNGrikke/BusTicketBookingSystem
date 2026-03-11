package com.ra.base_spring_boot.service;

import com.ra.base_spring_boot.dto.req.BulkCreateSeatRequest;
import com.ra.base_spring_boot.dto.resp.SeatResponse;
import com.ra.base_spring_boot.dto.resp.page.PaginationResponse;


public interface SeatService {
    PaginationResponse<SeatResponse> listByBus(Integer busId, Integer page, Integer size, String status);
    void bulkCreate(Integer busId, BulkCreateSeatRequest req);
    void delete(Integer busId, Integer seatId);
}