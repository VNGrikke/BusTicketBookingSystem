package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.response.ApiResponse;
import com.ra.base_spring_boot.dto.response.order.BookingOrderResponseDTO;
import com.ra.base_spring_boot.dto.response.page.PaginationResponse;
import com.ra.base_spring_boot.model.enums.TicketStatus;

public interface BookingOrderService {
    ApiResponse<PaginationResponse<BookingOrderResponseDTO>> listOrders(
            int page, int size, String sort, String keyword, Integer companyId, TicketStatus ticketStatus
    );
}
